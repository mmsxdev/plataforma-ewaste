# Transferência do PostgreSQL para a máquina do Felipe

Plano aprovado pela equipe em 24/11/2026. Quando este plano foi escrito, a transferência ainda não tinha sido feita, porque dependia de acesso à máquina do Felipe. Depois a equipe decidiu usar uma VPS como destino (ver [implantação](implantacao.md)), e os comandos abaixo continuam servindo de referência. A instância atual na máquina do Miguel e os volumes dela continuam guardados. Rafael é o operador do banco e Felipe cuida das cópias e da recuperação. Depois da troca, só uma instância será usada pela equipe para gravar dados.

## Preparação sem alterar a origem

1. Na máquina do Felipe, verificar Docker, containers, volumes e portas antes de iniciar qualquer serviço. Não reaproveitar volume desconhecido nem substituir configuração privada que já exista. Usar PostgreSQL 16 e uma cópia do repositório na revisão combinada, com `.env` próprio e senhas fortes. As senhas não devem ser publicadas, e a credencial do operador não deve ser distribuída.
2. Criar o destino com um volume novo e identificado, com acesso só local e sem nenhuma aplicação da equipe gravando nele. A máquina do Felipe precisa ter Docker, Java 21 e PowerShell 7. O caminho do repositório e o IP privado devem ser conferidos nela mesma, e não copiados do Windows do Miguel.
3. Combinar o horário da troca: parar as gravações das aplicações na origem e não aplicar migrations durante a cópia final. Se alguém gravar algo depois do backup, a cópia final precisa ser repetida. Bancos que divergiram não devem ser mesclados automaticamente.

## Backup e restauração de conferência

Na origem, na raiz do repositório, o comando que já existe é:

```powershell
pwsh -NoProfile -File infra/Backup-Team.ps1 -BackupRoot '<DIRETORIO_PRIVADO_DE_BACKUP>'
```

O pacote gerado deve ser transferido completo por um canal privado, incluindo `database.dump`, `manifest.json` e os uploads legados, quando houver. No perfil team, os bytes dos anexos e PDFs já vão no dump, mas referências a arquivos antigos em disco precisam dos arquivos correspondentes. Na chegada, conferir o SHA-256.

Na máquina do Felipe, depois de preparar o Compose e a configuração privada do destino:

```powershell
pwsh -NoProfile -File infra/Test-Restore.ps1 -BackupDirectory '<PACOTE_RECEBIDO>'
```

Esse script cria um banco **novo** com nome GUID, mantém esse banco e compara tabelas, linhas, assinaturas e bytes. Ele não restaura por cima de `DB_NAME`. Os dois comandos já foram executados localmente, mas a sequência entre dois computadores ainda não foi testada.

**Passar na comparação não deixa o banco restaurado pronto para os clientes.** O `Test-Restore.ps1` usa `--no-owner --no-privileges`, então o Rafael precisa conferir o proprietário e as roles e configurar, no banco de destino escolhido, CONNECT e USAGE, DML nas tabelas da aplicação, uso das sequências e privilégios padrão para objetos futuros. Também é preciso revogar o CREATE público e o acesso da role da aplicação ao histórico do Flyway, e manter a aplicação sem SUPERUSER, CREATEDB e CREATEROLE. O init do Compose não reaplica esses privilégios em um banco restaurado novo. Antes de promover o banco, testar que o DML é permitido e o DDL é negado. A conta de operador não deve ser usada para contornar falta de permissão no aplicativo.

## Ensaio e promoção coordenada

1. Escolher o banco restaurado que foi validado e anotar o nome dele, a revisão do Git e a versão do Flyway, para não apontar por engano para o banco vazio inicial. Testar primeiro o acesso local com o perfil team, sem que cada cliente rode o Flyway.
2. Configurar um IP privado fixo e liberar o acesso só para os IPs da equipe, usando `infra/Set-TeamAccess.ps1` no Windows como administrador. Se os computadores estiverem em redes diferentes, é preciso montar uma VPN privada antes. A porta não deve ser aberta no roteador nem para a internet.
3. Usar dados fictícios: criar um registro no aplicativo em um computador e consultá-lo no outro, enviar uma imagem e recuperar os mesmos bytes na outra instância e baixar um PDF conferindo a integridade. Testar também uma origem sem autorização. Anotar computadores, revisão, horários, comandos, resultados e hashes, sem credenciais.
4. Só depois dos testes, trocar de forma combinada as URLs privadas dos clientes para a máquina do Felipe e liberar as gravações no destino. A origem fica sem novas gravações e guardada para recuperação. Se a troca falhar antes de qualquer gravação nova no destino, todos voltam juntos para a origem. Se já houver dados novos no destino, a equipe para e planeja a recuperação para não perder registros, sem reativar duas bases independentes.

## Backup externo e evidência necessária

Com o PostgreSQL na máquina do Felipe, uma cópia no mesmo computador não é backup externo. Ainda falta definir uma pasta ou recurso protegido fora dele, quem tem acesso e como as cópias serão transportadas. A máquina do Miguel pode servir como destino externo, mas isso ainda não foi configurado nem testado. Este roteiro não cria nenhum agendamento novo de backup.

Para considerar a transferência concluída, precisamos de: backup e restauração aprovados no destino, privilégios conferidos, duas máquinas vendo o mesmo registro e o mesmo arquivo, origem sem autorização recusada, todos os clientes usando a mesma instância e cópia externa e recuperação com resultados anotados. Até lá, a situação é **transferência pendente**, e as evidências locais anteriores continuam em [testes](testes.md).
