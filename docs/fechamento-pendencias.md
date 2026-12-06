# Fechamento das pendências — revisão de 01/12/2026

Esta revisão complementa os relatórios e foi feita sobre o commit `f4379e8` da `main`. Os ensaios descritos aqui foram locais. Ainda faltam a implantação na VPS, o teste entre dois computadores, o estudo individual dos integrantes e o envio ao professor.

| Frente | O que já existe | Situação e o que falta |
| --- | --- | --- |
| VPS e banco comum | A mudança de destino para a VPS está em [implantação](implantacao.md#destino-revisto-para-vps--decisão-posterior) e [equipe](equipe.md). Felipe informou que fez a restauração e aplicou o UP no PC dele. | **Não verificado na VPS.** Precisamos de acesso ao ambiente do projeto para conferir a instância do PostgreSQL 16, a revisão do esquema, as permissões e a conectividade privada. O teste no PC do Felipe não vale para a VPS. |
| Dados e arquivos em dois computadores | T15 em [testes](testes.md). Os JSON antigos registram duas JVMs no mesmo Windows. | **Parcial.** Falta criar um registro no computador A e consultá-lo no B, enviar um arquivo em A e recuperar os mesmos bytes em B, baixar um PDF e comparar o SHA-256, e confirmar que contas e origens sem autorização são recusadas. O registro deve trazer os computadores usados, a revisão e os horários. |
| Backup fora do servidor | Os pacotes de backup e os ensaios locais existem. [Operação](operacao-banco.md) e [transferência](transferencia-felipe.md) descrevem os comandos. | **Não verificado fora do servidor.** Falta definir um destino protegido fora da VPS, copiar o pacote completo e comparar os hashes. Outra pasta no mesmo servidor não conta como backup externo. Rafael opera o banco e Felipe cuida das cópias e da recuperação. |
| Recuperação na VPS | A restauração local comparou 19 tabelas e três arquivos (19.422 bytes). Felipe também fez um ensaio de restauração no PC dele. | **Não verificado na VPS.** Falta restaurar em um banco novo e isolado, comparar tabelas, linhas, assinaturas e bytes, conferir os privilégios, recuperar um documento pelo aplicativo e medir quanto tempo leva, sem mexer no banco de origem. |
| Acessibilidade | Auditoria e reteste T14, correções do #26 e as verificações desta revisão. | **Parcial.** O resultado novo está mais abaixo. Ainda não testamos com leitor de tela real, e o trabalho não cobre todos os critérios da WCAG. |
| Apostila citada | [Normalização](normalizacao.md#fonte-da-disciplina-ainda-não-conferida-diretamente) registra a referência trazida pelo #23. | **Fonte não conferida.** Precisamos do original usado pelo Davi para conferir título, autoria, data, extensão e as páginas 3 e 5. Não encontramos o arquivo no repositório, nos arquivos locais nem na web. Até lá, os metadados ficam como estão, sem completar nada por suposição. |
| Estudo e ensaio individual | Focos em [equipe](equipe.md), no [roteiro do Davi](roteiro-davi.md) e no [roteiro do Miguel](roteiro-miguel.md). | **Sem registro ainda.** Cada integrante deve demonstrar uma história, a UML, o código, uma decisão e um teste, e anotar o resultado e as dificuldades depois do ensaio. O acesso ao portal, por si só, não mostra quais aulas foram concluídas. |
| Submissão | Os cinco PDFs, o código e as evidências estão no repositório. Formato e calendário estão em equipe.md. | **Não enviada.** Falta o local oficial de envio e, depois do envio, o comprovante. Prazo: 05/12/2026 às 23h59. Apresentação: 07/12/2026. |

## Ensaio remoto que falta executar

Felipe precisa passar o endereço do ambiente e um acesso restrito ao projeto, sem dar acesso de administração à VPS inteira. Com esse acesso dá para inspecionar os serviços e fazer o ensaio em conjunto. As credenciais não devem aparecer em chat, Git, PDF ou logs. Também precisamos de um segundo computador da equipe e de um destino externo protegido para a cópia.

Antes de mexer na VPS, vamos listar os containers, volumes, portas e a configuração que já existe. O destino agora é a VPS, então os passos antigos para o Windows do Felipe ficam só como histórico. O `infra/Set-TeamAccess.ps1` usa o firewall do Windows e não serve para uma VPS Linux. Antes de adaptar os comandos, é preciso confirmar o sistema operacional e a conectividade privada (rede privada ou VPN). O banco deve ficar acessível só para a equipe, e a aplicação não deve usar a conta de operador.

Todos devem usar a mesma instância e a mesma revisão do esquema. Só o operador roda as migrations, de forma combinada, e ninguém deve testar branches incompatíveis no banco comum. No perfil `team`, os bytes de anexos e PDFs ficam no PostgreSQL, mas arquivos antigos gravados em disco ainda precisam ser copiados à parte. Antes de afirmar que todos recuperam os mesmos arquivos, temos que conferir a configuração real do destino.

Os comandos que já existem são `infra/Backup-Team.ps1` e `infra/Test-Restore.ps1`. O segundo cria um banco novo com nome GUID e usa `--no-owner --no-privileges`, então a comparação dos dados não confere os privilégios. Essa conferência precisa ser feita à parte: a conta da aplicação deve ter CONNECT, USAGE, DML e uso das sequências, e não pode ter DDL, administração nem leitura do histórico do Flyway. O teste não deve restaurar por cima do banco comum nem apagar volumes.

## Estudo, ensaio e pacote

O roteiro do Miguel foi recuperado do commit `4af2487` como estava planejado. A trilha principal tinha término previsto em 01/12, o aprofundamento em 03/12 e a revisão com ensaio em 04/12. Essas datas são o planejamento; o que de fato acontecer será anotado no próprio roteiro.

Antes do envio, vamos conferir os cinco relatórios, os sumários, os diagramas, a planilha, o README e os links, e comparar os hashes das fontes com `docs/pdf/fontes-sha256.json`. Segredos, `.env`, backups privados e dados reais ficam fora do pacote. Também vamos anotar a revisão do Git entregue e guardar o comprovante de envio. Um ZIP antigo não serve como pacote final sem conferir o que mudou depois dele.

## Resultado complementar da acessibilidade

Os arquivos desta revisão estão em `docs/evidencias/pendencias-20261201/`. Separamos três coisas: o exame automático com axe, os testes de layout e ampliação e o uso de leitor de tela, que ainda não foi feito. Os itens que o axe marca como inconclusivos precisam de avaliação humana.

Corrigimos apenas os dois templates do seletor de localização: o mapa ganhou `role="region"`, que combina com o nome acessível dele. O resultado de antes e de depois da correção ficou salvo nas evidências. Nenhum PDF nem fonte dos cinco relatórios foi alterado nesta rodada.

Resultados de 01/12: `.\mvnw.cmd -B verify spotless:check` passou com 261 testes unitários e 99 de integração, 360 no total, sem falhas, erros ou testes ignorados. O axe examinou seis telas com as regras WCAG 2.0 e 2.1 de nível A e AA e não apontou violações. Os resultados inconclusivos caíram de seis para três depois que o mapa ganhou o papel semântico; os três que sobraram são de contraste e precisam de avaliação humana. Nenhuma regra foi desativada para chegar a esse resultado.

O layout das seis telas foi verificado em 390 e 320 px de largura, sem rolagem horizontal nem controles cortados. Testamos o zoom nativo do navegador em 200% em quatro telas (cadastro de geradora, cadastro de coletora, login e nova solicitação), sem usar zoom por CSS. Também conferimos visualmente o início e o fim do cadastro de coletora e da nova solicitação. Esse teste cobre o layout, não todos os critérios de acessibilidade.

Evidências: [resumo](evidencias/pendencias-20261201/verificacao.json), [axe inicial](evidencias/pendencias-20261201/a11y-antes.json), [axe após correção](evidencias/pendencias-20261201/a11y.json) e [zoom nativo](evidencias/pendencias-20261201/zoom-nativo.json). O axe foi usado só para o teste e não entrou como dependência da aplicação. Ainda faltam o teste com leitor de tela real e os outros pontos listados no resumo.
