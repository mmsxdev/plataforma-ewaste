# Configuração, implantação e demonstração

A equipe decidiu usar uma única instância de PostgreSQL 16, compartilhada por todos, e manter a aplicação como um monólito em Java 21, Spring Boot 3.5.16 e Thymeleaf. Cada computador pode executar a sua própria instância do aplicativo, enquanto o banco e os arquivos do perfil **team** são comuns a todos. O diagrama de implantação está em [implantacao.puml](uml/implantacao.puml).

## Transição operacional aprovada em 24/11/2026

Em 24/11 definimos que a máquina de Felipe Rohnelt seria a futura anfitriã do PostgreSQL, mas a transferência ainda não aconteceu. O banco de origem, na máquina de Miguel, continua em uso até que o backup e a restauração sejam feitos, os dados, arquivos e privilégios sejam conferidos e o acesso entre computadores seja testado. Rafael Camargo será o operador do banco, e Felipe cuidará das cópias e da recuperação. Até lá, não devemos usar cópias diferentes como se fossem o banco comum nem trocar as URLs antes de validar o destino.

A sequência de passos e as responsabilidades estão descritas em [operação](operacao-banco.md) e [equipe](equipe.md). Essa decisão não incluiu a configuração de IP, firewall ou VPN. Como Felipe vai hospedar o banco, um backup guardado apenas no computador dele não conta como cópia externa, e ainda precisamos definir um destino protegido fora dessa máquina.

## Perfis e responsabilidades

- **dev:** usado no desenvolvimento isolado. Roda o Flyway e os seeds de demonstração e, por padrão, guarda os arquivos em disco. Esse perfil não deve ser apontado para o banco da equipe.
- **team:** exige credenciais e URL explícitas, deixa o Flyway desligado e usa o Hibernate apenas para validar o esquema. O aplicativo não faz migrações e se conecta com um papel SQL de privilégios mínimos. Se faltar alguma configuração, a inicialização falha, sem voltar para localhost ou para uma senha padrão.
- **Operador autorizado:** prepara o banco, executa as migrações com uma credencial separada, cria as permissões, faz backup e restauração e avisa a equipe sobre a versão do esquema. Senhas e outros segredos nunca vão para o Git nem para os relatórios.

Os detalhes de operação e os scripts em uso estão em [banco-compartilhado-local.md](banco-compartilhado-local.md). Este documento não define um IP definitivo nem abre portas no firewall. Os endereços que aparecem como exemplo são apenas modelos, e a conexão dos colegas e o uso em duas máquinas ainda estão **PENDENTES**.

No preparo local, a publicação do PostgreSQL na interface de rede falhou no bind do Docker, e por isso usamos o loopback temporariamente. A rede estava classificada como pública e não alteramos o firewall. Nesse ensaio, o PostgreSQL ficou saudável em localhost:5432, o que permitiu validar o funcionamento local, mas não o acesso dos colegas. O IP detectado mudou de 10.21.145.125 para 192.168.2.7 durante o trabalho, e nenhum dos dois foi escolhido como endereço definitivo da equipe.

## Arquivos compartilhados

No perfil team, a classe `ArmazenamentoCompartilhado` grava os bytes e os metadados dos arquivos na tabela `arquivo_compartilhado` (migração V200), no mesmo PostgreSQL. Assim evitamos caminhos locais diferentes em cada máquina e a dependência de uma pasta SMB no protótipo, e um `pg_dump` consistente já inclui os arquivos. Fora do perfil team, continua sendo usado o `ArmazenamentoEmDisco`, com a pasta uploads existente. Arquivos antigos só são importados pelo operador, de forma explícita, depois do backup e da conferência das referências, e a origem não é apagada.

Essa escolha tem um custo: PDFs e fotos aumentam o tamanho do banco, o WAL e o tempo de backup e restauração. Por isso mantemos um limite por arquivo e medimos o tempo de recuperação. A decisão simplifica a demonstração de um projeto acadêmico pequeno, mas não seria a nossa recomendação de armazenamento para um sistema em grande escala.

## Configuração proposta e comandos

Antes de usar os comandos abaixo, confira os nomes das variáveis em `application-team.yml` e no guia operacional, e não copie as senhas de exemplo. Na raiz do repositório, com o JDK 21 selecionado:

```powershell
java -version
docker version
# Instância isolada para demonstração local, após configurar .env conforme .env.example:
docker compose up -d
.\mvnw.cmd -B verify
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=dev'
# Equipe: somente após operador preparar esquema/papel e fornecer configuração privada:
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=team'
```

Já executamos o `verify`, o perfil team com duas instâncias locais e o fluxo de demonstração; os resultados estão em [testes](testes.md). A configuração da equipe em rede e os comandos com endereço definitivo ainda são uma proposta. O comando `docker compose down -v` não deve ser usado quando os dados precisam ser mantidos, e os arquivos `.env` e os backups não devem ser versionados. A configuração local e a instância compartilhada são alternativas: não é preciso criar um segundo banco para usar o sistema.

## Demonstração funcional

1. Conferir `/actuator/health`, a versão do esquema e o perfil ativo, sem expor credenciais.
2. Usar contas e empresas fictícias, abrir `/mapa`, que mostra a lista textual de pontos, e filtrar por cidade e categoria.
3. Iniciar uma solicitação a partir de um ponto, informar material, categoria e quantidade e depois consultar o detalhe e o histórico.
4. Editar a solicitação enquanto ela está ABERTA e, para mostrar a rejeição, tentar uma categoria incompatível ou uma edição depois do aceite.
5. No percurso estendido, uma coletora apta aceita e agenda a coleta, registra a execução e conclui; em seguida, a geradora consulta os documentos simulados.
6. Mostrar o teste da AVL e o SQL acadêmico em uma instância isolada e conferir que acessos indevidos são negados.
7. No perfil team, validar o banco e a recuperação de um documento em uma segunda máquina autorizada. Enquanto esse ensaio não for feito, esse requisito operacional continua sem verificação.

## Backup e recuperação

Para o protótipo, propomos um backup lógico diário e outro antes de cada migração ou importação, com cópia fora do host e retenção de 7 cópias diárias e 4 semanais, de acordo com os recursos disponíveis e a validação da equipe. As **metas propostas** são RPO de 24 h e RTO de 2 h; são objetivos, e não valores medidos. O dump inclui os dados e os arquivos binários do perfil team. Também é preciso guardar, em local protegido, o procedimento de criação dos papéis e a configuração privada. Enquanto existirem arquivos antigos em disco, eles precisam de uma cópia separada.

Para aceitar uma cópia, ela deve ser restaurada em um banco novo e isolado, onde conferimos contagens, chaves estrangeiras, bytes e hashes e recuperamos um documento pelo aplicativo. Medimos o início e o fim da restauração e a perda simulada de dados e registramos tudo em testes.md. Durante o ensaio, a restauração nunca é feita por cima do banco compartilhado. Uma falha no host comum afeta toda a equipe, e alta disponibilidade não faz parte desta entrega.

## Resultado verificado em 24/11/2026

Na rodada anterior ao fechamento, o build completo passou com 229 testes unitários e 91 IT, sem falhas, erros ou testes ignorados. No Chrome headless, duas JVMs nas portas 18080 e 18081, ligadas ao mesmo PostgreSQL, passaram nas 12 verificações: cadastro fictício, consulta de pontos pela AVL, rejeição do POST com categoria incompatível, criação da solicitação 6, consulta na instância B, edição com a solicitação ABERTA, aceite e agendamento, rejeição da edição posterior com HTTP 409, upload de PNG compartilhado, destinação pela Procedure, conclusão com dois PDFs e download do CDF na instância B. Também exercitamos a tela móvel em 390 px e o foco por Tab, sem fazer ainda uma auditoria completa de acessibilidade. A evidência está em [e2e-duas-instancias.json](evidencias/e2e-duas-instancias.json).

O backup e a restauração por scripts foram feitos em um banco novo e isolado, que mantivemos para conferência. Foram restauradas 19 tabelas, incluindo o histórico do Flyway, e 3 arquivos com 19422 bytes no total, em 6,233 s. O resumo está em [restauracao-resumo.json](evidencias/restauracao-resumo.json).

No fechamento de 24/11/2026, o `verify spotless:check` passou com 236 unitários e 95 IT, e o E2E no Chromium passou em 12 de 12 verificações. As evidências são o [resumo Java](evidencias/fechamento-20261124/testes-resumo.json) e o [ensaio entre instâncias locais](evidencias/fechamento-20261124/resultado.json).

O roteiro de transferência para a máquina de Felipe está em [transferencia-felipe.md](transferencia-felipe.md) e ainda não foi executado. Como a restauração de ensaio não recria os privilégios, o operador precisa conferi-los antes de colocar o banco em uso.

## Destino revisto para VPS — decisão posterior

Em 25/11, a equipe trocou o plano de hospedar o banco no PC de Felipe por uma VPS administrada por ele. Felipe já concluiu, no próprio computador, a restauração local e a aplicação UP, mas a evidência dessa etapa ainda não foi anexada. A VPS ainda precisa ser configurada e liberada para a equipe, e depois disso precisamos testar dados, arquivos, rede e backup nela. Os integrantes terão acesso apenas ao que for do projeto, e a administração geral da VPS fica com Felipe. Por enquanto, a VPS não está implantada, e o teste local de 26/11 usou apenas a instância isolada na porta 15432.

## Limitações

O banco ainda não foi acessado a partir de dois computadores diferentes: as duas instâncias do aplicativo rodaram no mesmo Windows, e no ensaio de rede não havia uma segunda máquina disponível nem privilégio de administrador para configurar o firewall. Também não fizemos cópia de backup fora do anfitrião, e o tempo de 6,233 s vale apenas para o ensaio local, sem servir como medida de RTO, retenção ou disponibilidade remota. A VPS ainda não foi configurada nem verificada.
