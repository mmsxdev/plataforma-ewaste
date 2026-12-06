# PostgreSQL e arquivos compartilhados da equipe

## Decisão e justificativa acadêmica

Uma única máquina anfitriã roda o PostgreSQL 16 pelo Compose. Cada integrante roda o Spring Boot na própria máquina com o perfil `team`, apontando para a URL do MESMO servidor. O Docker fixa a versão principal do banco, deixa a configuração reproduzível e guarda os dados no volume persistente `ewaste-team-pg16`. Os dados são compartilhados porque todos se conectam à mesma instância; o Docker e o Git não sincronizam cinco bancos.

No perfil `team`, anexos e PDFs de até 10 MB são gravados como BYTEA na tabela `arquivo_compartilhado`, pela implementação `ArmazenamentoCompartilhado`. As referências continuam nas tabelas de negócio, e os controllers continuam verificando o dono antes do download. Assim, todas as aplicações recuperam os mesmos bytes, sem SMB e sem cinco pastas `uploads` diferentes. Um backup lógico pega esses arquivos e suas referências no mesmo snapshot. A opção serve para um protótipo pequeno, mas aumenta o volume do banco, o WAL e o tempo de recuperação, então não é uma proposta de armazenamento para grande escala.

Fora do perfil `team`, `ArmazenamentoEmDisco` continua usando a pasta `uploads`. Nada é importado ou apagado automaticamente. DBeaver e pgAdmin são clientes opcionais e não sincronizam servidores.

## Transição operacional aprovada em 24/11/2026

Em 24/11 a equipe decidiu que a máquina do **Felipe Rohnelt seria a futura anfitriã** do PostgreSQL. A transferência ainda não aconteceu, e depois a equipe decidiu usar uma VPS como destino (ver [implantação](implantacao.md)). A instância de origem, na máquina do Miguel, fica guardada até que backup, restauração, conferência de dados, arquivos e privilégios e o teste real entre computadores estejam feitos. **Rafael Camargo é o operador do banco, e Felipe cuida das cópias e da recuperação.** Ninguém deve usar cópias divergentes como banco comum nem trocar as URLs antes de validar o destino.

A sequência e as responsabilidades estão em [operação](operacao-banco.md) e [equipe](equipe.md). IP, firewall e VPN ainda não foram configurados, e a rede ainda não foi testada. Como o Felipe vai hospedar o banco, um backup só no computador dele não é externo: **o destino protegido fora dessa máquina ainda está pendente**.

## Preparação da anfitriã

1. Antes de iniciar, verificar `docker context show`, `docker ps -a`, `docker volume ls` e os rótulos dos volumes. Não apagar nem reaproveitar volume desconhecido e não usar `down -v`. Um volume anônimo guardado pode ainda conter dados antigos.
2. Só se ainda não houver `.env`, copiar `.env.example` e preencher senhas fortes e diferentes para o operador e para a aplicação. `.env`, backups e uploads estão no `.gitignore`. Não publicar a saída completa de `docker compose config`, porque ela mostra as senhas.
3. O Compose usa o projeto `ewaste-team` e o volume explícito `ewaste-team-pg16`. Se esse nome já pertencer a outro projeto, parar. As variáveis `POSTGRES_*` e o init das roles só valem para volume vazio e não trocam as senhas de um volume que já existe.
4. No início, manter `DB_BIND_IP=127.0.0.1` e `DB_URL=jdbc:postgresql://127.0.0.1:5432/ewaste`. Rodar `docker compose config --quiet` e `docker compose up -d db` e conferir a saúde do container. Essa etapa ainda não libera acesso para os colegas.
5. Aplicar só a revisão combinada e testada pelo operador: `.\infra\Migrate-Team.ps1 -ApprovedRevision '<SHA_COMBINADO_40_HEX>'`. Esse perfil usa a credencial `DB_USER/DB_PASSWORD`, aplica o Flyway e encerra. Para uma instância NOVA de demonstração, o operador pode usar `migrate,dev` depois de revisar os seeds fictícios. O perfil `dev` não deve ser usado no banco comum como rotina de cada integrante.
6. A role `DB_APP_USER` é criada sem SUPERUSER, CREATEDB ou CREATEROLE, com permissão para operar dados e sem CREATE no schema. Depois de migrar, o operador retira dela o acesso ao histórico do Flyway. Os quatro recursos SQL rodam como invoker, então a conta técnica não representa uma pessoa. A auditoria feita para a disciplina não é uma trilha à prova de alteração por quem tem CRUD.

## Publicação somente para os colegas

Reservar um IP privado (via DHCP) para a anfitriã. Lembrando que `localhost` na máquina do colega aponta para a própria máquina dele. Antes de alterar o bind, abrir o **PowerShell como Administrador** e liberar apenas os IPs privados autorizados, um por um:

```powershell
.\infra\Set-TeamAccess.ps1 -HostAddress '<IP_PRIVADO_ANFITRIA>' -TeamAddresses @('<IP_PRIVADO_COLEGA>')
```

O script não muda a categoria da rede. Ele cria a permissão para os IPs informados e bloqueios IPv4 complementares para a porta 5432, mesmo quando já existem regras anteriores mais abertas. Ele não abre o roteador, a internet nem a rede local inteira. Se já existirem regras do E-Waste, o script para para que alguém confira, e não apaga regras de outros programas. Docker Desktop e WSL podem exigir ajustes extras no firewall, e a única forma de ter certeza é testar a partir de uma origem autorizada e de outra não autorizada.

Só depois dessa proteção, ajustar no `.env` da anfitriã `DB_BIND_IP=<IP_PRIVADO_ANFITRIA>` e o host de `DB_URL` para o mesmo IP, e rodar `docker compose up -d db`. Conferir o IP atual com `Get-NetIPAddress`, porque ele já mudou uma vez durante os nossos testes; não copiar um IP antigo de log. Se o Docker não conseguir usar o endereço, conferir a interface e voltar ao bind local sem apagar o volume. A liberação da rede exige privilégio de administrador e ainda não foi feita.

## Configuração de cada integrante

Copiar `.env.team.example` para `.env` sem sobrescrever uma configuração existente, receber por canal privado apenas `DB_APP_USER/DB_APP_PASSWORD` e configurar `DB_URL=jdbc:postgresql://IP_PRIVADO_ANFITRIA:5432/ewaste`. A senha do operador nunca deve ser distribuída. Depois, rodar:

```powershell
.\mvnw.cmd spring-boot:run '-Dspring-boot.run.profiles=team'
```

As máquinas clientes não rodam o Compose no trabalho em equipe. O perfil `team` não deve ser combinado com `dev` nem com `migrate`. No `team`, o Flyway fica desligado e o Hibernate só valida o esquema. Branches com migrations novas ou incompatíveis usam Testcontainers ou um banco descartável isolado, e só a versão combinada é promovida pelo operador. Testes destrutivos nunca rodam no banco comum.

No DBeaver ou pgAdmin, usar o host privado da anfitriã, a porta 5432, o banco `ewaste`, o usuário limitado e a senha local. Se os computadores estiverem em redes diferentes, é preciso uma VPN privada com roteamento e regras para os IPs da equipe. Sem rede local ou VPN não há conexão simultânea, e a anfitriã precisa ficar ligada.

## Importação explícita de uploads legados

Primeiro, fazer o backup e conferir qual pasta tem os arquivos antigos. Um clone novo não tem a pasta `uploads`, e o Git não recupera arquivos ignorados nem volumes antigos do Docker. Se houver referências antigas que não foram importadas, o modo team recusa o download em vez de procurar o arquivo em outra pasta de cada máquina.

Com `STORAGE_DIR` apontando para a pasta original e usando a credencial do operador:

```powershell
.\infra\Migrate-Team.ps1 -ApprovedRevision '<SHA_COMBINADO_40_HEX>' -ImportLegacyUploads
```

A rotina lê as referências existentes de documentos e evidências, confere se o caminho está dentro da pasta raiz e se a assinatura bate, mantém o identificador e grava os bytes sem substituir registros que já existem. Os arquivos originais continuam no lugar. Se alguma referência não tiver um arquivo seguro, a importação para, e como o lote é transacional nada fica pela metade. A rotina não associa dados novos a arquivos perdidos.

## Backup, recuperação e aceite

Ver [operação do banco](operacao-banco.md). O `infra/Backup-Team.ps1` exporta o snapshot e um manifesto SHA-256. O `infra/Test-Restore.ps1` restaura só em um banco novo com nome GUID, compara tabelas, assinaturas e bytes e mantém a cópia. O dump inclui o BYTEA, mas os uploads legados precisam de cópia separada. Ainda é preciso copiar o backup para um destino protegido fora da anfitriã; o volume do Docker não faz isso sozinho.

O ensaio de 24/11 usou dois processos Spring na mesma máquina: criação de registro em A e consulta em B, e upload em A e download em B. Ainda falta o teste em dois computadores. Quando houver outro computador, liberar o IP dele, verificar a conexão e a autenticação, criar um registro em uma máquina e consultar na outra, enviar uma imagem e recuperar o PDF com a conta autorizada. Anotar horário, máquinas, resultado e hash, e testar também uma conta sem autorização. A rede só será considerada validada depois desse ensaio.

O script do operador confere se o HEAD e os fontes estão limpos, empacota e executa o JAR sem DevTools. Fazemos assim porque o exit code do Maven não mostra se a aplicação subiu: no modo de desenvolvimento, uma falha em restartedMain pode aparecer junto com BUILD SUCCESS. Seeds repetíveis que não existem no perfil de operação são ignorados na resolução, mas migrations versionadas ausentes não são ignoradas, e o script não executa repair.
