# Fechamento das pendências — revisão de 01/12/2026

Esta revisão complementa os relatórios e preserva seus registros históricos. A base examinada foi `f4379e8` da `main`. Os ensaios locais não comprovam implantação na VPS, teste entre dois computadores, estudo dos integrantes ou submissão ao professor.

| Frente | Evidência existente | Situação e condição de fechamento |
| --- | --- | --- |
| VPS e banco comum | Decisão posterior em [implantação](implantacao.md#destino-revisto-para-vps--decisão-posterior) e [equipe](equipe.md); Felipe relatou restauração e aplicação UP no seu PC. | **Não verificado na VPS.** Falta acesso ao ambiente do projeto e evidência da instância de PostgreSQL 16, revisão/esquema, permissões e conectividade privada. O relato no PC não comprova a VPS. |
| Dados e arquivos em dois computadores | T15 em [testes](testes.md); JSON históricos registram duas JVMs no mesmo Windows. | **Parcial.** Criar registro em A e consultar em B; enviar arquivo em A e recuperar os mesmos bytes em B; baixar PDF e comparar SHA-256; negar acesso a conta/origem sem autorização. Registrar computadores distintos, revisão e horários. |
| Backup fora da anfitriã | Pacotes e ensaios locais existem; [operação](operacao-banco.md) e [transferência histórica](transferencia-felipe.md) descrevem os comandos. | **Não verificado fora do host.** Definir destino protegido fora da VPS, copiar pacote completo e comparar hashes. Uma pasta diferente no mesmo servidor não é backup externo. Rafael opera o banco; Felipe responde pelas cópias e recuperação. |
| Recuperação na VPS | Restauração local formalizada comparou 19 tabelas e três arquivos/19.422 bytes; ensaio do PC de Felipe é relato posterior. | **Não verificado na VPS.** Restaurar em banco novo isolado; comparar tabelas, linhas, assinaturas e bytes; conferir privilégios; recuperar documento pelo aplicativo e medir a duração. Preservar a origem. |
| Acessibilidade | Auditoria e reteste T14, correções do #26 e evidências complementares desta revisão. | **Parcial.** Consultar o resultado novo abaixo. Leitor de tela real continua sem execução comprovada; não é declaração de conformidade WCAG completa. |
| Apostila citada | [Normalização](normalizacao.md#fonte-da-disciplina-ainda-não-conferida-diretamente) registra a referência trazida pelo #23. | **Fonte não conferida.** Obter o original usado por Davi e conferir título, autoria, data, extensão e páginas 3/5. As buscas realizadas no repositório, nomes de arquivos locais acessíveis e web não localizaram o original; isso não prova inexistência. Não substituir metadados por suposição. |
| Estudo e ensaio individual | Focos em [equipe](equipe.md), [roteiro do Davi](roteiro-davi.md) e [roteiro do Miguel recuperado](roteiro-miguel.md). | **Execução não comprovada.** Cada integrante demonstra uma história, UML, código, decisão e teste e registra resultado/dificuldades somente após o ensaio. Acesso ao portal não comprova aulas concluídas. |
| Submissão | Cinco PDFs, código e evidências existem; formato e calendário estão registrados em equipe.md. | **Não enviada.** Falta o destino oficial e, após envio real autorizado, o comprovante. Prazo: 05/12/2026 às 23h59; apresentação: 07/12/2026. |

## Ensaio remoto que falta executar

Felipe precisa disponibilizar o endereço do ambiente e uma forma de acesso restrita ao projeto, sem compartilhar a administração geral da VPS. O acesso deve permitir a inspeção dos serviços e a execução coordenada do ensaio, sem divulgar credenciais em chat, Git, PDF ou logs. Também é necessário um segundo computador da equipe e um destino externo protegido para a cópia.

Antes de alterar a VPS, inventariar containers, volumes, portas e configuração existente. A decisão atual é VPS; os passos antigos para o Windows do Felipe são históricos. `infra/Set-TeamAccess.ps1` usa firewall Windows e não configura uma VPS Linux. Confirmar o sistema operacional e a conectividade privada/VPN antes de adaptar comandos. Manter o banco restrito à equipe e a aplicação sem privilégios de operador.

Os integrantes devem usar a mesma instância e revisão de esquema. Somente o operador executa migrations coordenadas; não experimentar branches incompatíveis no banco comum. No perfil `team`, os bytes de anexos/PDFs usam o armazenamento PostgreSQL; arquivos legados em disco ainda exigem a cópia correspondente. Conferir a configuração real do destino antes de afirmar que todos recuperam os mesmos arquivos.

Os comandos existentes são `infra/Backup-Team.ps1` e `infra/Test-Restore.ps1`. O segundo cria um banco GUID novo e usa `--no-owner --no-privileges`: comparar dados não valida automaticamente os privilégios. Conferir CONNECT/USAGE/DML/sequências e negar DDL, administração e leitura do histórico Flyway à conta da aplicação. Não restaurar por cima do banco comum nem apagar volumes para concluir o teste.

## Estudo, ensaio e pacote

O roteiro do Miguel foi recuperado do commit `4af2487`, sem marcar atividades como realizadas. A trilha principal tinha término planejado em 01/12; aprofundamento em 03/12 e revisão/ensaio em 04/12. Datas anteriores permanecem planejamento histórico até registro do que ocorreu.

Antes da submissão: conferir os cinco relatórios, sumários, diagramas, planilha, README e links; confrontar os hashes das fontes com `docs/pdf/fontes-sha256.json`; excluir segredos, `.env`, backups privados e dados reais do pacote. Registrar a revisão Git entregue e o comprovante de envio. Não reutilizar um ZIP antigo como pacote final sem conferir as alterações posteriores.

## Resultado complementar da acessibilidade

O registro desta revisão fica em `docs/evidencias/pendencias-20261201/`. Distinguir o exame automatizado com axe, os testes de layout/ampliação e o uso efetivo de leitor de tela. Resultados inconclusivos do axe continuam exigindo avaliação humana; não equivalem a aprovação ou reprovação automática.

Foram corrigidos somente os dois templates do seletor de localização: o mapa passou a ter `role="region"`, compatível com seu nome acessível. O achado inicial e os resultados após a correção são preservados na evidência. Nenhum relatório PDF ou fonte que compõe os cinco PDFs foi alterado nesta rodada.


Resultados de 01/12: `.\mvnw.cmd -B verify spotless:check` aprovado com **261 testes unitários + 99 de integração = 360**, sem falhas/erros/ignorados. O axe examinou seis telas com regras WCAG A/AA 2.0/2.1 e não apontou violações automáticas. Os resultados inconclusivos passaram de seis para três após o papel semântico do mapa; os três restantes são de contraste e precisam de avaliação humana. Não foram suprimidas regras para obter esse resultado.

O layout das seis telas foi verificado a 390 e 320 px, sem rolagem horizontal ou controles fora da largura. O zoom **nativo de 200%** foi confirmado por `chrome.tabs.getZoom() = 2` em quatro telas (cadastro de geradora/coletora, login e nova solicitação), sem zoom CSS nessa rodada. Houve conferência visual do início/final do cadastro de coletora e da nova solicitação. É uma verificação de recorte de layout, não comprovação de todos os critérios de acessibilidade.

Evidências: [resumo](evidencias/pendencias-20261201/verificacao.json), [axe inicial](evidencias/pendencias-20261201/a11y-antes.json), [axe após correção](evidencias/pendencias-20261201/a11y.json) e [zoom nativo](evidencias/pendencias-20261201/zoom-nativo.json). A ferramenta axe foi instalada somente na pasta temporária ignorada `target/`; não há dependência nova na aplicação nem restauração de `tools/`. Leitor de tela real e os limites registrados no resumo continuam pendentes.
