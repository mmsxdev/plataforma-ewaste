# Operação, permissões, backup e recuperação

## Responsabilidades e preservação

O banco da equipe roda no Docker Compose com PostgreSQL 16, no projeto `ewaste-team` e com o volume `ewaste-team-pg16`. Apenas o operador usa `DB_USER/DB_PASSWORD` e o perfil `migrate`. Cada aplicação usa `DB_APP_USER/DB_APP_PASSWORD` e o perfil `team`, que não executa o Flyway e não tem permissão de CREATE no schema. A credencial do operador não é distribuída aos demais integrantes. O script de criação das roles só roda quando o volume está vazio. Se o volume já existir, o operador precisa inspecioná-lo e fazer as concessões de forma explícita, sem reinicializar o volume e perder dados.

Antes de criar o banco, listamos os containers, os volumes e os rótulos existentes na máquina, e nenhum deles era do E-Waste. Mantivemos os volumes anônimos e os recursos de outros projetos, mas não dá para afirmar que neles não exista algum dado antigo. Também lembramos que clonar o repositório não traz de volta o `.env`, os volumes nem a pasta `uploads` de instalações anteriores.

## Transição operacional aprovada em 24/11/2026

Primeiro, a equipe decidiu levar o PostgreSQL compartilhado para a **máquina de Felipe Rohnelt**, onde a restauração local já foi feita. Depois optamos por uma **VPS administrada por Felipe** como destino definitivo. **Rafael Camargo é o operador do banco e responsável pelas migrações, e Felipe cuida das cópias de segurança e dos ensaios de recuperação.** Até a transferência ser feita e validada, a instância atual continua na máquina de Miguel. A publicação na VPS e a configuração de rede para o acesso dos outros computadores ainda não foram feitas.

Antes da troca, o plano é:

1. Inventariar o ambiente de Felipe sem reaproveitar volumes desconhecidos.
2. Fixar a revisão do esquema que será transferida.
3. Gerar um backup consistente do banco e dos arquivos.
4. Restaurar esse backup em um destino isolado e conferir contagens, bytes, hashes, privilégios e pelo menos uma operação e um download no aplicativo.
5. Liberar o acesso apenas para as máquinas da equipe e fazer o teste real entre computadores.
6. Só então promover a instância de Felipe e trocar as URLs dos clientes de forma coordenada.

Durante a preparação, a cópia no destino não deve ser usada como um segundo banco comum, com escritas independentes. A origem não será apagada, e nenhum volume ou dado será substituído para concluir o ensaio.

Uma cópia guardada no mesmo servidor do banco não protege contra a perda desse servidor. Por isso, ainda precisamos definir um destino protegido fora da VPS, além de fazer o ensaio de rede entre as máquinas da equipe. As metas de frequência, retenção, RPO e RTO continuam sendo propostas, sem agendamento configurado.

## Política proposta para o protótipo

- Backup diário e também imediatamente antes de cada migração ou importação. A meta de RPO é de 24 horas, e o intervalo deve ser reduzido se o grupo não aceitar perder um dia de trabalho.
- Meta inicial de RTO de 2 horas, incluindo o provisionamento e a conferência do aplicativo. Essa meta não é uma garantia de disponibilidade.
- Retenção proposta de 7 cópias diárias e 4 semanais. Ainda não criamos o agendamento nem a exclusão automática das cópias antigas.
- Uma cópia protegida fora da máquina anfitriã continua necessária, porque um backup no mesmo disco se perde junto com ele.
- A configuração privada e as credenciais de recuperação devem ser guardadas em um canal protegido, fora do Git. O dump lógico não guarda as senhas das roles globais.

## Exportação consistente

No PowerShell 7, a partir da raiz do projeto:

```powershell
.\infra\Backup-Team.ps1
```

O script abre um snapshot do PostgreSQL e o mantém aberto enquanto faz o inventário e executa o `pg_dump --snapshot`, de modo que os dois enxergam o mesmo estado do banco. O dump usa o formato customizado, e o script compara o SHA-256 do arquivo antes e depois da cópia. O manifesto gerado guarda o commit Git, os horários em UTC, as contagens por tabela, as assinaturas dos registros e o total de bytes em BYTEA. O commit registrado é o HEAD, então alterações locais ainda não commitadas não aparecem nele. Para uma versão de entrega, o backup deve ser feito depois de fixar a revisão.

No perfil `team`, documentos e fotos ficam em `arquivo_compartilhado` e entram no mesmo snapshot que as referências a eles. A assinatura MD5 das linhas serve apenas para comparar o banco original com o restaurado e não é uma proteção criptográfica. A integridade dos documentos no aplicativo continua sendo verificada com SHA-256.

Se existir uma pasta `uploads` antiga, o script copia essa pasta e registra o SHA-256 de cada arquivo. Essa cópia é feita no sistema de arquivos, fora do snapshot SQL, e por isso as escritas precisam estar suspensas enquanto ela acontece. Os arquivos originais não são apagados.

## Recuperação de ensaio

```powershell
.\infra\Test-Restore.ps1 -BackupDirectory 'backups\PASTA_DO_BACKUP'
```

O script confere o SHA-256 do backup antes de criar qualquer banco e sempre cria um banco novo chamado `ewaste_restore_<GUID>`. A restauração acontece em uma transação, e no final o script compara tabelas, contagens, assinaturas e bytes. Ele nunca aponta para o banco comum, não usa `--clean` e não executa DROP. O banco de ensaio e os dumps temporários ficam guardados para revisão, e um manifesto JSON registra a duração e o resultado do ensaio.

Esse ensaio não troca automaticamente o banco da equipe. Em uma recuperação real, o operador precisa recriar as roles, conferir os privilégios (que a restauração de ensaio não restaura), validar a revisão do esquema, apontar uma aplicação para o banco restaurado e testar uma operação e um download antes de mudar a conexão. As URLs de todos os integrantes só devem ser trocadas depois desse procedimento.

## ACID e limites

O cadastro e a criação de solicitações usam transações. O aceite é feito com uma atualização condicional no banco, a edição usa bloqueio e o rastreio aplica as mudanças de estado uma de cada vez. O teste de rollback, a procedure e a trigger mostram a atomicidade e a consistência, e os testes concorrentes mostram como os conflitos são tratados. A durabilidade depende também do volume, do WAL, do disco e da capacidade de recuperação, e não apenas de `@Transactional`.

No perfil `team`, o conteúdo dos arquivos é gravado na mesma transação JDBC de quem chamou a operação, então uma falha na emissão de um documento pode desfazer tanto o arquivo quanto os metadados. Com o armazenamento local, as gravações em disco não são desfeitas junto com o PostgreSQL. Os eventos `AFTER_COMMIT` podem abrir outra transação, então o fluxo que passa por esses eventos não forma uma única transação do início ao fim.

## Evidências desta entrega

Os resultados estão no documento de testes e na pasta `docs/evidencias/`. Restauramos uma cópia com dados fictícios e comparamos inclusive os anexos e os PDFs. O tempo medido corresponde ao volume pequeno desta demonstração e não serve como estimativa do RTO em outra máquina ou com mais dados. Para cumprir o RPO proposto, as cópias também precisam ser feitas na frequência definida.

## Execução das migrações pelo operador

O script Migrate-Team.ps1 foi executado com sucesso na revisão commitada, sem recarregar os seeds. Em uma tentativa de importação de arquivos, o script encontrou cinco referências fictícias do seed de homologação que não tinham arquivo local e interrompeu o lote, como esperado. Não criamos documentos para preencher essas referências nem as removemos. Os três arquivos reais do ensaio no perfil team continuam disponíveis no banco. A importação de um arquivo local válido, com preservação da origem e sem duplicação ao repetir a operação, foi aprovada no teste ArmazenamentoCompartilhadoIT.

No Windows, é preciso encerrar as instâncias do aplicativo que estejam usando o mesmo target/*.jar antes de empacotar, porque o arquivo aberto pode impedir o repackage. Se o empacotamento falhar, o script para antes de mexer no banco. Processos de outros projetos não devem ser encerrados.

O roteiro de transferência já está escrito; falta executá-lo no destino final, a VPS.

## Conclusão

O banco de dados do E-Waste foi modelado no PostgreSQL 16 com 18 tabelas de aplicação e de infraestrutura, chaves primárias e estrangeiras, restrições CHECK e UNIQUE e migrations aditivas com Flyway. Parte das regras de negócio também foi levada para o banco por meio de uma View de acompanhamento, uma Function de compatibilidade do ponto, uma Stored Procedure de destinação e uma Trigger de auditoria. Os testes automatizados e a restauração local de ensaio tiveram resultado aprovado. Para fechar a operação compartilhada, ainda faltam a cópia de segurança fora da máquina anfitriã, a transferência do banco para a máquina de Felipe e o teste de acesso entre computadores. Até lá, as metas de RPO de 24 horas e RTO de 2 horas continuam sendo metas propostas.

## Referências

POSTGRESQL GLOBAL DEVELOPMENT GROUP. **PostgreSQL 16 Documentation: Backup and Restore; Database Roles; Transaction Isolation**. Disponível em: https://www.postgresql.org/docs/16/backup.html; https://www.postgresql.org/docs/16/user-manag.html; https://www.postgresql.org/docs/16/transaction-iso.html. Acesso em: 24 nov. 2026.
