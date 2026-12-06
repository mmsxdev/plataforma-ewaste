# Plataforma E-Waste

Protótipo acadêmico B2B desenvolvido no Projeto Integrador do 4º período de Engenharia de Software da Faculdade SENAI FATESG (2026-2). O objetivo do E-Waste é organizar o descarte de resíduos eletrônicos, conectando empresas geradoras a pontos de recebimento e a coletoras homologadas. Pelo sistema, a empresa identifica e classifica os materiais, consulta pontos por cidade e categoria, solicita a coleta e acompanha o histórico. A primeira coletora apta que aceitar a solicitação assume a operação. Quando a coleta, a destinação e as mídias previstas são concluídas, o sistema emite CDF, laudo e certificado simulados. O recorte B2B foi confirmado pelos professores em 24/11/2026, como registrado em [docs/equipe.md](docs/equipe.md).

> Projeto acadêmico. Não há integração SINIR/IBAMA ou cobrança implementada, e os documentos gerados levam a marca "documento simulado".

## Stack

Java 21 · Spring Boot 3.5 (Web, Thymeleaf, Security, Data JPA, Validation) · PostgreSQL 16 · Flyway · OpenPDF · Leaflet · JUnit 5, Testcontainers, ArchUnit · GitHub Actions

## Pré-requisitos

- Git
- JDK 21 (ex.: [Temurin](https://adoptium.net/))
- Docker Desktop, necessário na máquina que hospeda o banco e para rodar os testes com Testcontainers (quem só usa a aplicação não precisa subir o PostgreSQL)
- IntelliJ IDEA Community ou VS Code com Extension Pack for Java
- DBeaver (opcional, para consultar o banco)

Você **não** precisa instalar o Maven: use o `mvnw` do projeto.

## Como rodar

A equipe usa um único PostgreSQL, hospedado em uma máquina da equipe (a anfitriã). Para rodar a aplicação como cliente, basta ter o Java 21 e acesso à anfitriã pela rede local ou VPN. O Docker só é necessário na anfitriã e para executar os testes de integração.

```powershell
git clone https://github.com/mmsxdev/plataforma-ewaste.git
cd plataforma-ewaste
# Somente se ainda não existir .env:
Copy-Item .env.team.example .env
# Preencha DB_URL da anfitriã e DB_APP_USER/DB_APP_PASSWORD recebidos por canal privado.
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=team'
```

O cliente não sobe outro banco. A preparação da anfitriã, a inspeção dos volumes, as migrations e o firewall estão explicados no [guia de banco compartilhado](docs/banco-compartilhado-local.md). Para testar mudanças de esquema, use Testcontainers ou um banco descartável, nunca a instância comum.

Abra http://localhost:8080 e confira `/actuator/health`. Nos nossos testes, rodamos duas instâncias no mesmo computador, nas portas 18080 e 18081; o acesso a partir de outra máquina ainda não foi testado.

## Equipe: PostgreSQL e arquivos compartilhados

O passo a passo está em [docs/banco-compartilhado-local.md](docs/banco-compartilhado-local.md). Cada cliente recebe uma configuração privada baseada em `.env.team.example`, com `DB_URL`, `DB_APP_USER` e `DB_APP_PASSWORD`. O perfil team desliga o Flyway e guarda os arquivos enviados dentro do próprio PostgreSQL, de modo que todos enxergam os mesmos dados e arquivos. Dados antigos e arquivos em disco são mantidos e só entram no banco por importação explícita. Não publique senhas, dumps ou o arquivo `.env`.

```powershell
# Cliente, após receber .env privado e o operador preparar o esquema:
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=team'
# Somente operador, com DB_URL, DB_USER e DB_PASSWORD privados de migração:
.\infra\Migrate-Team.ps1 -ApprovedRevision '<SHA_COMBINADO_40_HEX>'
```

O script confere a revisão, gera o pacote sem DevTools, executa o perfil migrate e encerra; ele não é usado no dia a dia. O endereço definitivo do servidor e as regras de rede ainda estão pendentes.

## Documentação do PI e demonstração

- [Equipe, funções e decisões](docs/equipe.md)
- [Requisitos, histórias e critérios de aceitação](docs/requisitos.md)
- [Matriz de rastreabilidade](docs/rastreabilidade.md)
- [Arquitetura e privacidade](docs/arquitetura.md) e [contratos](docs/contratos.md)
- [Diagramas UML e DER](docs/uml/) e [banco de dados e dicionário das 18 tabelas](docs/banco-dados.md)
- [Estrutura de Dados II: árvore AVL integrada](docs/estrutura-dados.md)
- [Teoria da Computação: lógica e criptografia didática](docs/teoria-computacao.md)
- [Administração e identidade](docs/administracao.md), [premissas de custos](docs/custos-premissas.csv)
- [Testes e resultados](docs/testes.md) e [implantação e demonstração](docs/implantacao.md)
- [Guia de uso](docs/guia-sistema.md), [guia técnico](docs/guia-tecnico.md) e [perguntas para apresentação](docs/perguntas-respostas.md)
- [Relatórios em PDF](docs/pdf/), gerados a partir dos arquivos Markdown acima (não confundir com os documentos simulados que o sistema emite)

Na demonstração, consultamos `/mapa`, escolhemos um ponto e uma categoria, cadastramos uma solicitação identificando os materiais, consultamos a situação e o histórico e corrigimos a descrição enquanto a solicitação está ABERTA. Para mostrar uma rejeição, usamos um ponto que não aceita a categoria escolhida ou tentamos editar a solicitação depois do aceite. A árvore AVL é carregada com os dados do banco antes dos filtros e da busca, e a migration `V601` reúne a View, a Function, a Procedure e a Trigger usadas no fluxo.

Rafael é o operador do banco e Felipe é o responsável pelos backups e pela recuperação. O banco comum está hoje no computador de Miguel e será transferido para uma VPS administrada por Felipe; até a transferência ser validada, a instância de Miguel é mantida. Todos os dados do protótipo são fictícios e o sistema não está em produção.

## Entrega Dev 1 (P1)

Cadastro em `/cadastro/geradora` e `/cadastro/coletora`, login em `/login` e painel por perfil em `/painel`. O cadastro valida CNPJ, e-mail, senha, coordenadas e raio da coletora; grava empresa e usuário na mesma transação, protege a senha com BCrypt e publica `EmpresaCadastradaEvent` para o módulo de homologação. CNPJ e e-mail duplicados são recusados, inclusive com restrição de unicidade no banco. E-mails são comparados sem distinção de maiúsculas.

`UsuarioAtual` e `EmpresaConsulta` já usam implementações reais. A navbar e os painéis mostram os atalhos de cada perfil. A coletora envia documentos e pede análise em `/coletora/homologacao`, e o ADMIN aprova ou reprova em `/admin/homologacoes`. A aprovação pode gerar alertas retroativos para solicitações abertas dentro do raio da coletora. Ainda não há ação de suspensão na interface, e as telas de financeiro e de notificações não foram concluídas. O cadastro da coletora não dispensa a homologação (Dev 2).

O layout reutilizável está em `templates/fragments/layout.html`, com os fragmentos `head(titulo)`, `navbar` e `rodape`. A navbar reserva `#aviso-notificacoes` para o Dev 5. O seletor compartilhado `static/js/shared/seletor-localizacao.js` usa `#mapa-localizacao`, `#latitude` e `#longitude`. O mapa precisa de internet para carregar o Leaflet e o OpenStreetMap, mas as coordenadas também podem ser preenchidas manualmente.

O roteiro de revisão e apresentação desta parte está em [docs/entrega-dev1.md](docs/entrega-dev1.md). A tela “Minha empresa” e o acabamento extra das páginas de erro ficaram para a P2, e o teste de ponta a ponta desta etapa está em [docs/testes.md](docs/testes.md).

No PowerShell, se o `java` padrão apontar para uma versão antiga, configure o JDK 21 antes do Maven:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21' # ajuste para sua instalação
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd verify
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=team'
```

Para consultar o banco no DBeaver ou no pgAdmin, conecte em `localhost:5432` no modo individual. No modo compartilhado, use o IP privado da anfitriã em todas as máquinas, inclusive nela mesma. O banco se chama `ewaste`, e o usuário e a senha são os definidos em `DB_APP_USER` e `DB_APP_PASSWORD`. Para que toda a equipe trabalhe com os mesmos dados, siga o guia de [banco compartilhado na rede local](docs/banco-compartilhado-local.md). No perfil team, os uploads e PDFs ficam em colunas BYTEA no PostgreSQL, sem necessidade de pasta compartilhada (SMB).

**Usuários de exemplo** (perfil dev, senha `senha123`): `admin@teste.com`, `geradora@teste.com`, `coletora@teste.com` e `coletora2@teste.com`. Detalhes em [docs/contratos.md](docs/contratos.md).

## Comandos do dia a dia

| Objetivo | Linux/Mac | Windows |
| --- | --- | --- |
| Subir o banco (somente anfitriã) | `docker compose up -d` | igual |
| Parar o banco (manutenção combinada) | `docker compose down` | igual |
| Inspecionar containers e volumes antes de qualquer limpeza | `docker compose ps -a` / `docker volume ls` | igual |
| Formatar o código | `./mvnw spotless:apply` | `mvnw.cmd spotless:apply` |
| Build + todos os testes | `./mvnw verify` | `mvnw.cmd verify` |
| Só testes unitários | `./mvnw test` | `mvnw.cmd test` |
| Rodar a aplicação | `./mvnw spring-boot:run -Dspring-boot.run.profiles=team` | `mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=team` |

O build formata o código automaticamente (Spotless). No CI, código fora do formato reprova o PR.

## Módulos e donos

A tabela abaixo mostra como dividimos os módulos do código no início do projeto. As funções de cada integrante no fechamento e as revisões cruzadas estão em [docs/equipe.md](docs/equipe.md). Mudanças no módulo de um colega são combinadas com ele e feitas pelos pacotes `api`.

| Pacote (`br.com.ewaste.*`) | Responsabilidade | Dono | Rotas |
| --- | --- | --- | --- |
| `usuario`, `shared` | Cadastro, login, perfis, layout, segurança | Dev 1 — Miguel | `/`, `/login`, `/cadastro/**`, `/painel` |
| `homologacao`, `armazenamento` | Homologação de coletoras e arquivos | Dev 2 — Felipe | `/coletora/homologacao`, `/admin/homologacoes` |
| `solicitacao`, `roteamento` | Solicitação, alertas por região e aceite | Dev 3 — Davi | `/geradora/solicitacoes`, `/coletora/oportunidades` |
| `rastreio`, `documento` | Rastreio da coleta e documentos PDF | Dev 4 — Guilherme | `/coletora/coletas`, `/geradora/documentos`, `/verificar/**` |
| `notificacao`, `mapa`, `monetizacao` | Notificações, mapa público e cobrança | Dev 5 — Rafael | `/notificacoes`, `/mapa`, `/api/public/**`, `/admin/financeiro` |

Organização interna de cada módulo:

```
<modulo>/
├── api/          # o que outros módulos podem usar: interfaces + DTOs (records)
├── web/          # controllers e formulários
├── dominio/      # entidades JPA, enums, regras
├── servico/      # casos de uso (@Service) e implementações do api/
└── repositorio/  # interfaces Spring Data JPA
```

Templates em `src/main/resources/templates/<modulo>/` e scripts em `src/main/resources/static/js/<modulo>/`.

## Convenções

- **Regra de módulos:** um módulo só importa `outroModulo.api` ou `shared`. O teste `ArquiteturaTest` reprova o build se a regra for quebrada.
- **Entre módulos, referência por id** (`Long geradoraId`), nunca por entidade JPA de outro módulo.
- **Nomes:** classes em PascalCase (`SolicitacaoService`), métodos e variáveis em camelCase, tabelas e colunas em snake_case no singular (`solicitacao`, `peso_estimado_kg`), rotas em kebab-case (`/admin/pontos-descarte`). Domínio em português; sufixos técnicos em inglês (`Controller`, `Service`, `Repository`).
- **Migrações Flyway** (`src/main/resources/db/migration`): base `V1`; Miguel `V100–V199`; Felipe `V200–V299`; Davi `V300–V399`; Guilherme `V400–V499`; Rafael `V500–V599`. Nunca edite uma migração que já está na `main`: crie outra.
- **Dados de exemplo** (`db/seed`, só no perfil dev): migrações repetíveis `R__<nn>_seed_<modulo>.sql`, idempotentes (`ON CONFLICT DO NOTHING`).
- **Testes:** `*Test.java` para unitários (rodam em `test`) e `*IT.java` para integração com banco real via Testcontainers (rodam em `verify`, precisam do Docker aberto).

## Fluxo de trabalho com Git

```bash
git switch main && git pull origin main          # sempre partir da main atualizada
git switch -c feat/<seu-nome>/<tarefa>            # ex.: feat/davi/aceite-concorrente
# ... código + testes ...
git add -p
git commit -m "feat(solicitacao): cria formulário de nova solicitação"
git fetch origin && git rebase origin/main        # sincronizar (todo dia e antes do PR)
./mvnw verify
git push -u origin feat/<seu-nome>/<tarefa>
```

Depois abra o Pull Request no GitHub. O merge é por **Squash and merge**, depois de 1 aprovação e com o CI verde.

**Commits** seguem `tipo(módulo): descrição no imperativo`. Tipos: `feat`, `fix`, `test`, `refactor`, `docs`, `chore`, `build`, `ci` e `contrato` (mudança em `shared/events` ou em um pacote `api`, que exige 2 aprovações).

**Branches** são curtas (1 a 2 dias), uma por tarefa, com o nome no formato `feat/<nome>/<tarefa>` ou `fix/<nome>/<tarefa>`.

Documentação complementar: [normalização dos relatórios](docs/normalizacao.md), [transferência planejada do banco](docs/transferencia-felipe.md) e [diagrama de sequência da homologação](docs/uml/sequencia-homologacao.puml).
