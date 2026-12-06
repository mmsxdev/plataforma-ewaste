# Dev 3 — Solicitação e roteamento (Davi)

Esta entrega cobre os módulos `solicitacao` e `roteamento`, as rotas `/geradora/solicitacoes` e `/coletora/oportunidades`, as tabelas `solicitacao`, `solicitacao_item` e `alerta_solicitacao` e as migrações na faixa V300–V399. Os contratos publicados estão em [contratos.md](contratos.md): `SolicitacaoConsulta`, `TransicaoSolicitacao` e os eventos de criação, alerta, aceite e agendamento.

## Como explicar o fluxo

1. A geradora preenche a solicitação com os materiais, os itens e o local da coleta (por CEP, mapa ou coordenadas). `SolicitacaoService.criar` grava a solicitação e os itens numa transação. Ponto inativo ou categoria incompatível é recusado sem gravação parcial.
2. Depois do commit, `RoteamentoListener` recebe `SolicitacaoCriadaEvent` (AFTER_COMMIT, transação própria). `FiltroRegiao` escolhe as coletoras homologadas cujo raio alcança o local, da mais perto para a mais longe; distância igual ao raio entra. Cada uma recebe um alerta. Sem nenhuma, a geradora vê "Nenhuma coletora apta na sua região".
3. Quando uma coletora é aprovada depois, `AlertaAoHomologar` gera alertas retroativos das solicitações ABERTAS dentro do raio dela.
4. A coletora alertada vê a oportunidade em `/coletora/oportunidades` e aceita. O aceite é um único `UPDATE ... WHERE id = :id AND status = 'ABERTA'`: retorna 1 para quem venceu e 0 para quem chegou depois. O banco garante que só uma coletora assume, sem trava na aplicação.
5. A vencedora agenda e pode reagendar a retirada. Reagendar altera a data e mantém AGENDADA, sem criar uma transição AGENDADA → AGENDADA. Daí em diante o módulo `rastreio` (Dev 4) registra coleta e destinação, usando `TransicaoSolicitacao`.
6. As transições feitas pela entidade passam por `TransicoesSolicitacao`; o aceite aplica a mesma regra diretamente no `WHERE` do UPDATE atômico. O fluxo implementado é ABERTA → ACEITA → AGENDADA → COLETADA → CONCLUIDA. ABERTA → CANCELADA ou EXPIRADA estão previstas na máquina de estados, sem tela ou rotina que as dispare no protótipo. Uma transição proibida pela entidade lança `TransicaoInvalidaException`; no aceite concorrente, a atualização que retorna 0 é recusada pelo serviço.

A geradora edita descrição e identificação dos itens somente enquanto a solicitação está ABERTA. Depois do aceite, abrir a tela de edição (GET) devolve HTTP 409; um POST feito de uma tela já aberta é recusado com mensagem no formulário (HTTP 200), sem alterar os dados.

## Roteiro manual

1. Perfil `dev`. Entre como `geradora@teste.com` (senha `senha123`, conta fictícia do seed) e abra **Solicitações**. A de 250 kg com 5 HDs está ABERTA e alertada; a de Campinas mostra que não há coletora apta na região.
2. Crie uma solicitação nova: um item completo, peso e local. Abra o detalhe e confira o histórico.
3. Edite a descrição enquanto ABERTA.
4. Entre como `coletora@teste.com`, abra **Oportunidades**, aceite a de 250 kg e agende a retirada.
5. Volte como geradora: a solicitação aparece AGENDADA e a edição já não é permitida.
6. Entre como `coletora2@teste.com` (Rio de Janeiro, fora do raio): a solicitação de São Paulo não aparece nas oportunidades dela.

## Testes

`./mvnw verify` executa, com PostgreSQL real:

- `AceiteConcorrenteIT`: duas coletoras aceitam ao mesmo tempo e exatamente uma vence (T11).
- `RegrasR1R2IT`: o teste de R1, (b ∧ h) → c, verifica que toda coletora apta no raio recebe alerta. Os cenários negativos também cobrem a regra de exclusão c → h, que é uma regra a mais e não sai só da implicação R1. O teste de R2, (c ∧ d) → i, verifica que a coletora alertada que aceita publica `SolicitacaoAceitaEvent` (i), que dispara o rastreio. O teste sem alerta verifica a pré-condição d → c, e não a contrapositiva de R2. A segunda parte, em que o evento leva ao status ACEITA gravado no histórico, é verificada à parte em `FluxoRastreioIT.eventosAutomaticosEntramNaLinhaDoTempoUmaVez`.
- `RoteamentoIT`, `FiltroRegiaoTest` e `AlertaAoHomologarTest`: raio, ordem por distância e alertas retroativos.
- `SolicitacaoIT`, `OportunidadeIT`, `AgendamentoIT` e `FluxoPiIT`: criação, propriedade, oportunidades, agendamento e fluxo completo.
- `TransicoesSolicitacaoTest` e `TransicaoSolicitacaoServiceTest`: máquina de estados.
- `SolicitacaoControllerTest`: validação do formulário, acesso por perfil e associação de erros para leitor de tela (T14, trazida pelo #28).

## Contribuição registrada

Pull requests abertos por Davi Fraga no repositório, com a data de integração na `main` quando houver. A lista mostra a autoria no GitHub, e não as horas trabalhadas.

| PR | Data | Entrega |
| --- | --- | --- |
| #9 | 09/11/2026 | Domínio, máquina de estados e implementações reais dos contratos |
| #10 | 09/11/2026 | Telas da geradora para pedir e acompanhar coletas |
| #12 | 09/11/2026 | Oportunidades alertadas para a coletora |
| #13 | 09/11/2026 | Aceite atômico: só a primeira coletora fica com a coleta |
| #14 | 09/11/2026 | Agendamento e reagendamento pela vencedora |
| #15 | 09/11/2026 | Testes das regras lógicas R1 e R2 com o fluxo real |
| #17 | 09/11/2026 | Desfecho correto quando o aceite não acontece |
| #11 | 10/11/2026 | Roteamento por raio ao criar a solicitação |
| #16 | 10/11/2026 | Integração de aceite e agendamento e seed de demonstração |
| #23 | fechado em 27/11/2026 | Referências ABNT do relatório de Estrutura de Dados II; commit incorporado pelo #25 |
| #26 | 01/12/2026 | Auditoria de acessibilidade T14 (RF09), integrada junto com as correções do #28 |
| #28 | 01/12/2026, pelo #26 | Correções da auditoria T14 e reteste |

Revisão cruzada prevista em [equipe.md](equipe.md): com Guilherme, transições, histórico e rejeições. Roteiro de estudo e da apresentação: [roteiro-davi.md](roteiro-davi.md).
