# Guia técnico e execução da demonstração

Este guia complementa os outros documentos do projeto: os requisitos estão em [requisitos](requisitos.md), as decisões de arquitetura em [arquitetura](arquitetura.md) e a operação do banco compartilhado em [banco-compartilhado-local](banco-compartilhado-local.md). Ele não contém credenciais e não substitui os scripts do operador.

## 1 Estrutura e versões

Usamos Java 21, Spring Boot 3.5.16, Thymeleaf, Spring Security, JPA/JDBC, PostgreSQL 16 e Flyway; as versões exatas estão no `pom.xml`. Backend e frontend formam um monólito modular, e cada módulo expõe um pacote `api` para se comunicar com os outros. O banco tem 18 tabelas da aplicação e de infraestrutura, além da tabela de controle do Flyway. O dicionário de dados e o DER estão em [banco-dados](banco-dados.md) e na pasta [uml](uml/).

Na consulta de pontos, os dados seguem o caminho `PontoColetaRepository` → `PontosColetaService` → `ArvoreAvl` → consulta/busca → `PontosColetaController`. A solicitação usa a interface `mapa.api.PontosColeta`, sem depender da implementação interna do módulo de mapa. O `SolicitacaoController` monta a `Solicitacao` com a empresa autenticada e chama `SolicitacaoService.criar(nova)`. O serviço grava a solicitação e publica um evento dentro da transação; os listeners de roteamento e de rastreio rodam depois do commit (AFTER_COMMIT) e gravam em uma nova transação (REQUIRES_NEW). A posição dos listeners no diagrama não indica a ordem em que eles executam.

## 2 Preparar o ambiente sem misturar bancos

Rafael é o operador do banco e das migrations, e Felipe é o responsável pelas cópias de segurança e pela recuperação. O banco comum está na máquina de Miguel e será transferido para um servidor administrado por Felipe; até a transferência ser validada, a instância de Miguel é preservada. O IP e as regras de firewall do novo servidor ainda não foram definidos. Quando o banco estiver hospedado com Felipe, uma cópia guardada na mesma máquina não servirá como backup externo, e o destino dessa cópia externa ainda está em aberto. Mais detalhes em [equipe](equipe.md) e [operação](operacao-banco.md).

Antes de começar, confira o JDK, o Docker e a versão do repositório combinada com a equipe. O banco comum tem dados que precisam ser preservados, então os testes de ponta a ponta usam um banco **novo e isolado**, com porta e volume próprios, preparado pelo operador com as migrations e os dados fictícios. O `.env` e os arquivos privados ficam fora do Git; não cole credenciais em terminais compartilhados nem em capturas de tela.

Só o operador executa `infra/Migrate-Team.ps1 -ApprovedRevision <SHA-40-confirmado>`. O script confere a revisão e o estado do repositório e interrompe a execução se encontrar erros. A opção `-IncludeDemoData` serve apenas para o banco fictício de demonstração, e não para a preparação do banco comum. Se uma migração for recusada, não use repair, clean ou reset para contorná-la; o procedimento de backup e recuperação está em [operação](operacao-banco.md). Como o script pode mudar, confira os parâmetros atuais antes de executá-lo.

O migrador compara o HEAD com a revisão aprovada e verifica **o diretório de trabalho, o index e os arquivos novos, inclusive os ignorados**, nos caminhos protegidos (`src/main`, `pom.xml`, o wrapper e a pasta `.mvn`, além do próprio script). Documentos, PDFs locais e a pasta target não bloqueiam a execução. O build é feito a partir de um `git archive` da revisão aprovada, em um diretório temporário próprio, sem levar o target, o `.env` ou arquivos soltos, e o script confere se o build alterou essas entradas. Só o JAR gerado dessa forma pode ser executado. As credenciais continuam na configuração privada original e não são copiadas para o diretório temporário. Se o script bloquear a execução, a solução é corrigir e aprovar a origem, e não apagar arquivos ou trocar o SHA sem revisão.

Testamos essa proteção em 11 cenários isolados ([migrador-cenarios.json](evidencias/fechamento-20261124/migrador-cenarios.json)), incluindo alterações no index, SQL ignorado e documentos sem relação com o código. Nos cenários permitidos, a chamada Java foi simulada, ou seja, esses testes verificam a proteção do script e não executam uma migração real no banco comum.

O perfil **team** usa `DB_URL`, `DB_APP_USER` e `DB_APP_PASSWORD`, não executa o Flyway e apenas valida o esquema. O operador usa uma credencial separada. Nesse perfil, o `ArmazenamentoCompartilhado` guarda os bytes e os metadados dos arquivos no PostgreSQL; nos outros perfis, o armazenamento em disco continua funcionando. Assim, os arquivos são compartilhados pelo próprio banco e entram no mesmo backup, sem depender de uma pasta SMB.

## 3 Duas instâncias de demonstração

Com o JAR da revisão aprovada pronto e as variáveis do banco isolado configuradas, abra dois terminais na raiz do projeto:

```powershell
# Terminal A, banco fictício isolado já configurado:
java -jar target/plataforma-ewaste-0.0.1-SNAPSHOT.jar --spring.profiles.active=team --server.port=18080
# Terminal B, mesma configuração de banco fictício:
java -jar target/plataforma-ewaste-0.0.1-SNAPSHOT.jar --spring.profiles.active=team --server.port=18081
```

Confira `/actuator/health` nas duas portas. Esses comandos não criam o banco nem compilam o JAR. Nesse ensaio, as duas instâncias rodam no mesmo computador; para usar o banco a partir de outra máquina ainda é preciso definir a rede, o IP e o firewall e fazer o teste. Um IP detectado automaticamente não deve ser tratado como a configuração definitiva.

## 4 Testes e ferramentas reproduzíveis

```powershell
.\mvnw.cmd -B spotless:check
.\mvnw.cmd -B verify
```

Os testes Java usam um banco descartável criado pelo Testcontainers, e não o banco comum.

O teste de ponta a ponta de 24/11 passou nas 12 verificações, usando um banco isolado na porta 15432; o JSON e as imagens estão em `docs/evidencias/fechamento-20261124`. Na regressão do fechamento passaram 331 testes Java (236 unitários e 95 de integração), sem falhas, erros ou testes ignorados, e o `spotless:check` foi aprovado. Os resultados das rodadas seguintes estão em [testes](testes.md).

## 5 Artefatos e integridade

Os diagramas estão em `docs/uml`, com as fontes `.puml` e as imagens PNG. Os relatórios estão em `docs/pdf`, gerados a partir das fontes Markdown, e o hash de cada fonte fica em `docs/pdf/fontes-sha256.json`. Depois de fechar as fontes e os resultados, renderizamos os diagramas, exportamos os PDFs e conferimos visualmente os tipos SQL, as chaves primárias, os atributos, as tabelas e as quebras de página. Os relatórios de Estrutura de Dados II, Teoria da Computação e Administração e a planilha só são gerados de novo quando suas fontes mudam.

O manifesto SHA-256 serve para detectar alterações nas fontes e nos diagramas; ele não funciona como assinatura de autoria. As evidências de cada rodada de testes ficam em pastas próprias, com as datas originais. O RSA calculado à mão (`RsaManual`) aparece no relatório de Teoria da Computação, separado do BCrypt e do SHA-256 usados de fato no sistema.

## 6 Demonstração técnica individual

Escolha uma história ou critério de aceitação em requisitos.md, encontre o caso de uso e o serviço correspondentes, mostre um teste aprovado e explique as decisões e os limites daquela parte. Algumas sugestões: a árvore AVL entre o banco e a consulta de pontos, a validação de ponto ativo e categoria, a transação que rejeita sem gravar nada pela metade, a edição limitada por empresa e por estado, a Procedure de destinação com a Trigger, e o armazenamento binário compartilhado entre instâncias. As áreas de cada integrante estão em [equipe](equipe.md), mas todos estudam o fluxo inteiro. Para se preparar, use também as [perguntas e respostas](perguntas-respostas.md).

Em 24/11/2026 incluímos os cinco autores e a turma nos relatórios, registramos as responsabilidades em equipe.md, revisamos os custos e passamos os relatórios para o formato com capa, folha de rosto e sumário paginado. A conferência dessas mudanças está em [verificacao.json](evidencias/confirmacoes-equipe-20261124/verificacao.json). O plano de transferência do banco está no [roteiro de transferência](transferencia-felipe.md).

A homologação funciona assim: a coletora envia os documentos e pede a análise, o ADMIN aprova ou reprova, e o `AlertaAoHomologar` gera os alertas retroativos após a aprovação. Ainda não há ação de suspensão na interface. Os resultados dos testes estão em [testes](testes.md).
