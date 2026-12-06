# Contratos entre módulos (PR 0)

Tudo o que um módulo oferece aos outros está aqui. Mudar um contrato exige um PR próprio, do tipo `contrato(...)`, aprovado pelos donos afetados. Prefira **adicionar** a remover ou renomear.

## Banco de dados

Esquema inicial em `src/main/resources/db/migration/V1__schema_inicial.sql`, com o dono de cada tabela comentado. Entre módulos, a referência é **por id**; nunca mapeie com JPA a entidade de outro módulo.

| Tabela | Dono |
| --- | --- |
| `empresa`, `usuario` | Dev 1 — Miguel |
| `homologacao`, `documento_homologacao` | Dev 2 — Felipe |
| `solicitacao`, `solicitacao_item`, `alerta_solicitacao` | Dev 3 — Davi |
| `evento_rastreio`, `midia_destruida`, `documento_emitido` | Dev 4 — Guilherme |
| `notificacao`, `ponto_descarte`, `plano`, `assinatura`, `lancamento` | Dev 5 — Rafael |

## Ciclo da solicitação (`solicitacao.api.StatusSolicitacao`)

```
ABERTA -> ACEITA -> AGENDADA -> COLETADA -> CONCLUIDA
ABERTA -> CANCELADA | EXPIRADA
```

Só o módulo `solicitacao` altera o status. O Dev 4 pede `marcarColetada` e `marcarConcluida` via `TransicaoSolicitacao`.

## Interfaces (`<modulo>.api`)

| Interface | Implementa | Usa | Implementação atual |
| --- | --- | --- | --- |
| `usuario.api.UsuarioAtual` | Dev 1 | todos | Real: `IdentidadeService` (usuário autenticado, persistido e ativo) |
| `usuario.api.EmpresaConsulta` | Dev 1 | Dev 2, 3, 4, 5 | Real: `EmpresaConsultaService` (repositório JPA) |
| `homologacao.api.ColetorasAptas` | Dev 2 | Dev 3 | Real: `ColetorasAptasService` |
| `armazenamento.api.Armazenamento` | Dev 2 | Dev 2, Dev 4 | Real: `ArmazenamentoEmDisco` fora de team; `ArmazenamentoCompartilhado` em team |
| `solicitacao.api.SolicitacaoConsulta` | Dev 3 | Dev 3, Dev 4 | Real: busca por id, lista da coletora e `listarAbertas()` para alerta retroativo |
| `solicitacao.api.TransicaoSolicitacao` | Dev 3 | Dev 4 | Real: transições para coletada e concluída |
| `rastreio.api.RastreioConsulta` | Dev 4 | Dev 3 | Linha do tempo da solicitação |
| `documento.api.EmissorDocumentos` | Dev 4 | Dev 4 | Emissão após a conclusão do rastreio |

O login usa a implementação real `IdentidadeService`, com consulta por e-mail sem distinção de maiúsculas, BCrypt e bloqueio de contas inativas. As interfaces e os DTOs de `usuario/api` são atendidos pelas implementações reais. A tela customizada `templates/usuario/login.html` é servida por `UsuarioController`; Spring Security processa a autenticação.

## Consulta de pontos e adequação PI

`mapa.api.PontosColeta` oferece `consultar(cidade,tipo)`, `buscar(id)`, `buscarParaHistorico(id)` e `validar(id,tipos)`, que devolvem projeções `PontoResumo`. `PontosColetaService` carrega os registros ativos via JDBC numa `ArvoreAvl` própria antes da busca, do percurso e dos filtros. O módulo `solicitacao` usa só esse contrato público para validar o ponto escolhido e não acessa a implementação interna do mapa. As colunas `ponto_descarte_id` e `solicitacao_item.identificacao` foram adicionadas na V600 aceitando nulo, para que os registros antigos não precisem de valores inventados. Em toda solicitação nova, cada item precisa de identificação, com ou sem ponto, e a coleta no endereço sem ponto continua válida. `buscarParaHistorico` também encontra pontos que deixaram de receber pedidos, para que a referência antiga continue consultável.

O contrato de `Armazenamento` não mudou: fora do perfil team a implementação é `ArmazenamentoEmDisco`, e no perfil team é `ArmazenamentoCompartilhado`, que grava os bytes no PostgreSQL (V200). Não é preciso SMB. Referências antigas não são apagadas nem importadas automaticamente. Os clientes no perfil team não rodam o Flyway; quem aplica as migrations é o operador. `RastreioService` chama a procedure `registrar_destinacao_pi`, da V601, dentro da transação de destinação. Os detalhes estão em [sql-recursos.md](sql-recursos.md).

## Eventos de domínio (`shared.events`)

Publicar: `ApplicationEventPublisher.publishEvent(new XxxEvent(...))` dentro da transação do caso de uso.
Ouvir: `@TransactionalEventListener` (roda depois do commit). Se o listener grava no banco, use também `@Transactional(propagation = Propagation.REQUIRES_NEW)`.

| Evento | Publicado por | Ouvido por |
| --- | --- | --- |
| `EmpresaCadastradaEvent(empresaId, tipo)` | Dev 1 | Dev 2 (cria homologação PENDENTE para coletoras) |
| `ColetoraHomologadaEvent(coletoraId)` | `HomologacaoService.aprovar` (Dev 2) | `roteamento.servico.AlertaAoHomologar` (Dev 3), AFTER_COMMIT/REQUIRES_NEW; alertas retroativos de ABERTAS no raio |
| `ColetoraReprovadaEvent(coletoraId, motivo)` | Dev 2 | Dev 5 |
| `SolicitacaoCriadaEvent(solicitacaoId, geradoraId)` | Dev 3 | Dev 3 (roteamento), Dev 4 |
| `AlertasEnviadosEvent(solicitacaoId, coletoraIds)` | Dev 3 | Dev 4, Dev 5 (notifica as coletoras) |
| `SemColetoraNaRegiaoEvent(solicitacaoId, geradoraId)` | Dev 3 | Dev 5 (avisa a geradora) |
| `SolicitacaoAceitaEvent(solicitacaoId, geradoraId, coletoraId)` | Dev 3 | Dev 4, Dev 5 (notifica e lança TAXA_MATCH) |
| `SolicitacaoAgendadaEvent(solicitacaoId, geradoraId, agendadaPara)` | Dev 3 | Dev 4, Dev 5 |
| `ColetaRegistradaEvent(solicitacaoId, geradoraId)` | Dev 4 | Dev 5 |
| `DocumentoEmitidoEvent(documentoId, solicitacaoId, geradoraId, tipo)` | Dev 4 | Dev 5 (notifica e lança TAXA_DOCUMENTO) |

## Rotas

A tabela define prefixos e regras de acesso; nem todo prefixo tem telas prontas. `/admin/financeiro`, `/admin/pontos-descarte`, `/coletora/assinatura`, `/notificacoes` e `/api/notificacoes/**` ainda não têm fluxo de interface completo nesta entrega, e os links para eles foram retirados da navegação. Os eventos marcados como ouvidos pelo Dev 5 são contratos para o futuro e ainda não têm listener implementado.

| Prefixo | Acesso | Módulos |
| --- | --- | --- |
| `/`, `/login`, `/cadastro/**`, `/mapa`, `/api/public/**`, `/verificar/**` | público | Dev 1, Dev 5, Dev 4 |
| `/geradora/**` | GERADORA | Dev 3 (`/geradora/solicitacoes`), Dev 4 (`/geradora/documentos`) |
| `/coletora/**` | COLETORA | Dev 2 (`/coletora/homologacao`), Dev 3 (`/coletora/oportunidades`), Dev 4 (`/coletora/coletas`), Dev 5 (`/coletora/assinatura`) |
| `/admin/**` | ADMIN | Dev 2 (`/admin/homologacoes`), Dev 5 (`/admin/pontos-descarte`, `/admin/financeiro`) |
| `/painel`, `/notificacoes`, `/api/notificacoes/**` | autenticado | Dev 1, Dev 5 |

## Cobrança

Este contrato ainda não foi implementado no fluxo atual. Os valores das tarifas seriam configurados em `application.yml` (`app.tarifas.*`). A `TAXA_MATCH` é paga pela coletora e a `TAXA_DOCUMENTO`, pela geradora. Índices únicos no banco impedem cobrança em dobro do mesmo evento.

## Usuários de exemplo (perfil dev)

Senha de todos: `senha123`

| E-mail | Perfil | Empresa |
| --- | --- | --- |
| `admin@teste.com` | ADMIN | — |
| `geradora@teste.com` | GERADORA | Geradora Exemplo Ltda (São Paulo) |
| `coletora@teste.com` | COLETORA | Recicla Centro (São Paulo, raio de 50 km) |
| `coletora2@teste.com` | COLETORA | EcoColeta Rio (Rio de Janeiro, a ~360 km: fora do raio) |

### Contrato de homologação implementado

`/coletora/homologacao` oferece consulta, upload em `/documentos`, envio em `/enviar` e download próprio em `/documentos/{id}`. `/admin/homologacoes` lista análises, aprova em `/{id}/aprovar`, reprova em `/{id}/reprovar` e consulta arquivos em `/{id}/documentos/{documentoId}`. Os POSTs exigem CSRF e o perfil correto, e o serviço só aceita aprovar ou reprovar quando a homologação está EM_ANALISE. A reprovação guarda o motivo e permite que a coletora envie de novo. Não há endpoint de tela para suspender. `AlertaAoHomologar` também usa `SolicitacaoConsulta.listarAbertas()` e, antes de gravar a oportunidade retroativa, verifica a aptidão, o raio e se o alerta já existe.
