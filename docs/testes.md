# Testes, critérios de aceitação e evidências

No fechamento de 24/11/2026, a suíte Java passou com 236 testes unitários e 95 de integração (IT), sem falhas, erros ou testes ignorados, e o `spotless:check` foi aprovado. Na mesma rodada, o ensaio de ponta a ponta no Chromium passou em 12 de 12 verificações, os testes Node de configuração passaram em 6 de 6 e o teste de proteção do script de migração passou em 11 de 11. Os resumos dessa rodada estão em `docs/evidencias/fechamento-20261124/`. Nas revisões seguintes a suíte cresceu, e a última rodada, de 02/12/2026, terminou com 271 testes unitários e 99 de integração. As limitações dos testes estão reunidas na seção final deste documento.

## Ambiente e comandos

Os testes usam JDK 21, Maven Wrapper e Docker para o Testcontainers, com um PostgreSQL de teste descartável, separado do banco compartilhado da equipe. Testes destrutivos nunca devem ser executados contra os dados da equipe. No PowerShell, a partir da raiz do repositório:

```powershell
java -version
docker version
.\mvnw.cmd -B spotless:check
.\mvnw.cmd -B verify
.\mvnw.cmd -B test -Dtest=RsaManualTest
```

Antes do fechamento, o `verify` terminou com **BUILD SUCCESS** e 320 testes (229 unitários e 91 IT), sem falhas, erros ou testes ignorados. Os totais foram conferidos pela leitura dos XML de 18 suítes do Surefire e 17 do Failsafe, e o Spotless também foi aprovado nessa rodada. Os relatórios ficam em `target/surefire-reports/` e `target/failsafe-reports/`, e o JaCoCo é gerado quando estiver configurado. Não informamos porcentagem de cobertura porque não geramos um relatório específico para isso. A configuração do CI está em `.github/workflows/ci.yml`. O comando `spotless:apply` altera o código, enquanto `spotless:check` apenas confere a formatação.

## Matriz de casos

O fluxo principal do sistema é a criação de uma solicitação de descarte a partir de um ponto de coleta compatível. O cenário de sucesso desse fluxo é o T05, e o cenário de rejeição por regra de negócio é o T06.

| Caso | Critério e preparação fictícia | Ação e resultado esperado | Evidência e resultado |
| --- | --- | --- | --- |
| T01 | CA01, usuário de teste com e-mail `.invalid` e empresa fictícia | Cadastrar e autenticar; a senha é armazenada com BCrypt e não aparece novamente | APROVADO no verify e no cadastro fictício pelo navegador (check 2 do E2E). |
| T02 | CA01, repetição de e-mail ou CNPJ de teste | Rejeitar o cadastro sem criar empresa parcial | APROVADO no verify, nos cenários do CadastroIT. |
| T03 | CA02/03, material "Notebook de demonstração", categoria Informática, quantidade 2 | Persistir e recuperar identificação, categoria e quantidade; quantidade zero é rejeitada | APROVADO no verify, no FluxoPiIT e na persistência do E2E. |
| T04 | CA04, ponto fictício ativo em cidade fictícia que aceita a categoria | Os pontos saem do banco, passam pela AVL e pelo filtro e são listados; sem ponto compatível, aparece uma mensagem; a árvore mantém ordem e balanceamento | APROVADO no ArvoreAvlTest, no FluxoPiIT e no check 3 do E2E. |
| T05 | CA05/06, geradora e ponto compatível | A partir da consulta, escolher ponto e categoria, criar a solicitação e consultar detalhe e histórico | APROVADO no E2E: a solicitação 6 foi gravada pela instância A e consultada pela B (checks 5 e 6). |
| T06 | CA05, ponto inativo ou categoria incompatível | Um POST direto é rejeitado e nenhuma solicitação parcial é criada | APROVADO no verify e no check 4 do E2E, em que o POST com categoria incompatível foi rejeitado. |
| T07 | CA07, solicitação ABERTA da própria empresa | Editar descrição e identificação, mantendo ponto, categoria, quantidade e local | APROVADO no verify e na edição de solicitação ABERTA no check 7 do E2E. |
| T08 | CA07/08, outra empresa ou solicitação já ACEITA | Edição e acesso negados, sem alteração no banco | APROVADO no verify (propriedade e estado) e no check 9 do E2E, que recebeu HTTP 409 após o aceite. |
| T09 | CA10, coleta com mídias previstas | A conclusão é rejeitada sem coleta, destinação e todas as mídias; com os requisitos completos, a conclusão é permitida | APROVADO no verify. No E2E, a coleta sem mídias foi concluída após a destinação e emitiu dois PDFs. |
| T10 | CA08, duas geradoras | O download de documento de outra empresa é negado e um hash alterado é detectado | APROVADO no verify (outra geradora e hash). No E2E, o CDF foi baixado pela mesma geradora na instância B. |
| T11 | RNF02, transação com erro e aceite concorrente | Fazer rollback e permitir só uma coletora vencedora | APROVADO no verify, nos testes de rollback, concorrência e transições. |
| T12 | BD, instância isolada | Executar View, Procedure, Function e Trigger, conferir permissões e fazer backup e restauração | APROVADO no RecursosSqlIT e na restauração isolada local, feita em 6,233 s. A cópia fora do host está PENDENTE. |
| T13 | TC, inteiros didáticos sem dados pessoais | O RSA feito à mão cifra 7 em 13 e decifra de volta para 7 (d = 27); as tabelas-verdade são conferidas | APROVADO no `RsaManualTest` (6 testes) em 01/12/2026, com as duas tabelas conferidas no relatório. |
| T14 | CA09, navegador desktop e tela estreita | Percorrer as telas por teclado, conferindo foco, rótulos, mensagens e alternativa textual | APROVADO nos critérios auditados após o reteste de 27/11/2026 (ver [Auditoria de acessibilidade](#auditoria-de-acessibilidade-t14)): borda dos campos com 3,69:1, anel de foco com 3,77:1, ponto marcado no mapa por teclado (Enter ou Espaço no centro) ou por coordenadas manuais, e erros da nova solicitação associados aos campos. A auditoria de 26/11 tinha resultado PARCIAL. No reteste ficaram PENDENTES leitor de tela real, zoom de 200% e Lighthouse/axe; zoom e axe foram verificados depois, em 02/12, em parte das telas. Antes disso, o check 12 do E2E já tinha exercitado 390 px e foco via Tab. |
| T15 | RNF05, duas máquinas autorizadas com o mesmo banco team | Um documento gravado em uma instância é recuperado na outra, com conexão e permissões corretas | PARCIAL: duas JVMs nas portas 18080 e 18081, no mesmo Windows, compartilharam dados e upload. O teste com duas máquinas está PENDENTE. |

Os testes Java citados ficam em `src/test/java/br/com/ewaste/`. Todos os dados usados são fictícios. Antes de qualquer demonstração, revisamos as massas antigas, principalmente CNPJs que possam coincidir com uma organização real, e não usamos dados pessoais de colegas para executar os casos.

## Registro de execução

| Data e responsável | Comando e ambiente | Resultado obtido | Relatório |
| --- | --- | --- | --- |
| 24/11/2026, execução coordenada pelo líder | `.\mvnw.cmd -B verify`, JDK 21, Docker e PostgreSQL descartável | BUILD SUCCESS, 229 unitários + 91 IT, sem falhas, erros ou ignorados | target/surefire-reports/ e target/failsafe-reports/ |
| 24/11/2026, execução coordenada pelo líder | Chrome headless, duas instâncias team nas portas 18080 e 18081 no mesmo Windows | 12/12 checks, com sucesso e rejeição, e dados e arquivos compartilhados | [e2e-duas-instancias.json](evidencias/e2e-duas-instancias.json) e seis PNG |
| 24/11/2026, execução coordenada pelo líder | Backup-Team.ps1 e Test-Restore.ps1, em banco novo isolado que foi mantido | 19 tabelas, incluindo flyway_schema_history; 3 arquivos com 19422 bytes; 6,233 s | [restauracao-resumo.json](evidencias/restauracao-resumo.json) |
| 24/11/2026, execução coordenada pelo líder | `pow` do Python para o RSA didático | Saída 13, 7 e 1 | Cálculos reproduzíveis em teoria-computacao.md |
| 26/11/2026, Davi Fraga | Auditoria T14 com perfil dev, PostgreSQL descartável e Chromium automatizado em 1366 px e 390 px | PARCIAL: 3 critérios por tela, com 2 falhas de contraste de componente e 1 limitação de teclado no mapa | [Auditoria de acessibilidade](#auditoria-de-acessibilidade-t14) e PNG em evidencias/acessibilidade-20261126/ |
| 27/11/2026, Davi Fraga | Reteste T14 após as correções, com `.\mvnw.cmd -B verify spotless:check` no mesmo ambiente da auditoria | BUILD SUCCESS, 250 unitários + 97 IT, sem falhas; contraste, mapa por teclado e erros associados aprovados | [Reteste](#reteste-após-correções-27112026) e PNG em evidencias/acessibilidade-20261127/ |

## Roteiro individual

Cada integrante deve escolher uma história, localizar a UML e a implementação correspondentes, explicar uma decisão de projeto e apresentar um teste associado com o resultado obtido. As áreas principais e as revisões cruzadas foram definidas pela equipe em [equipe.md](equipe.md). Todos estudam o fluxo completo, e cada um demonstra o seu foco: Miguel fica com Design, identidade e segurança; Davi com requisitos, solicitação e AVL; Guilherme com rastreio, documentos e Teoria; Felipe com qualidade, armazenamento e recuperação; e Rafael com SQL, BDII, Administração e custos. O registro individual e o ensaio de cada integrante ainda serão feitos.

## Evidências do navegador e limites

O registro do ensaio está em [e2e-duas-instancias.json](evidencias/e2e-duas-instancias.json), com 12 checks e `passed=true`. As capturas de tela são [home](evidencias/01-home.png), [pontos](evidencias/02-pontos.png), [rejeição](evidencias/03-rejeicao.png), [consulta em outra instância](evidencias/04-outra-instancia.png), [documentos](evidencias/05-documentos.png) e [móvel](evidencias/06-mobile.png).

Nesse ensaio, criamos uma geradora fictícia e consultamos os pontos pela AVL. O servidor rejeitou uma categoria inválida, e em seguida criamos a solicitação 6, que foi consultada e editada pela outra instância. Com uma coletora do seed, a solicitação foi aceita e agendada, e uma edição posterior foi rejeitada com HTTP 409. Um PNG enviado pela instância A foi recuperado na B com o mesmo SHA. Depois registramos a destinação pela Procedure, concluímos a coleta, o que gerou dois PDFs, e baixamos o CDF pela instância B. O SHA-256 do PDF está no JSON. Os casos com mídias e a negativa de acesso a outra empresa foram cobertos por testes de integração separados, porque a troca entre instâncias no E2E não envolve empresas diferentes.

A restauração foi feita em um banco novo, com nome isolado, que mantivemos para conferência. Os 6,233 s se referem a esse ensaio local.

Antes do fechamento também conferimos o `spotless:check`, que foi aprovado, e a importação de arquivos legados: com um arquivo válido e execução repetida, o teste de integração adicional passou (total final de 91 IT). O script do operador executou a migração sem o perfil dev depois de uma inicialização com seeds e terminou com código 0. Já a tentativa de importar referências dos seeds que não tinham arquivos falhou de forma controlada, e por isso a registramos como falha, e não como recuperação.

## Rodada de fechamento da auditoria

A rodada anterior, guardada em [testes-resumo.json](evidencias/testes-resumo.json), teve **320 testes (229 unitários + 91 IT)**, sem falhas, erros ou ignorados. Os arquivos de E2E e de restauração dessa rodada mantêm a data e o escopo originais.

Na rodada de fechamento, os **331 testes Java (236 unitários + 95 IT)** passaram sem falhas, erros ou ignorados, o `spotless:check` foi aprovado e o E2E passou em 12 de 12 verificações. As evidências estão em `docs/evidencias/fechamento-20261124/`, ao lado dos JSON e PNG anteriores. Também conferimos a configuração do ensaio (fuso de São Paulo, data futura e URLs locais distintas) em 6 testes, que passaram e não entram no total Java.

O resultado do E2E de fechamento está em [resultado.json](evidencias/fechamento-20261124/resultado.json), execução `fechamento-20261124-final`, de 24/11/2026. Usamos Node v22.21.1, Playwright 1.65.1 e o Chromium gerenciado 159.0.8154.6, sem dependências fora do repositório. Duas JVMs locais, nas portas 18080 e 18081, se conectaram ao banco isolado de auditoria na porta 15432 e criaram a solicitação **5**. A data de retirada foi calculada no momento do teste e ficou em 26/11/2026, às 9h27, no horário de São Paulo. A mesma pasta tem seis PNG e um CDF fictício, e o JSON registra o hash do PDF. A solicitação 6 citada antes pertence ao ensaio anterior.

O teste de proteção do script de migração passou nos 11 cenários registrados em [migrador-cenarios.json](evidencias/fechamento-20261124/migrador-cenarios.json). Nos cenários permitidos, Java e Maven são simulados, então esse teste confere as proteções do script, e não uma migração real do banco comum. Nessa rodada também corrigimos o DER lógico, que passou a mostrar os atributos VARCHAR e NUMERIC e a PK caminho, e a UML, que agora mostra a empresa como opcional para o ADMIN, a assinatura criar(Solicitacao) e os listeners AFTER_COMMIT e REQUIRES_NEW separados. As imagens foram geradas de novo antes dos PDFs que as usam.

O resultado Java consolidado está em [testes-resumo.json](evidencias/fechamento-20261124/testes-resumo.json), obtido dos XML do Surefire e do Failsafe depois de `.\mvnw.cmd -B verify spotless:check` (BUILD SUCCESS). Antes da rodada final, a regressão mostrou que HomeControllerTest e AcessoIT ainda esperavam links que não existem mais. Ajustamos esses testes para a navegação atual, mantendo a verificação de autenticação e logout. Os testes específicos `.\mvnw.cmd -B -Dtest=ItemFormTest,SolicitacaoControllerTest -Dit.test=FluxoPiIT,SolicitacaoIT,RegrasR1R2IT verify` também passaram (17 IT), mas eles já fazem parte dos 331.

Também executamos `pwsh -NoProfile -File infra/tests/Test-Migrate-Team.ps1`, que passou em 11 de 11 cenários com Java e Maven simulados, e o ensaio de ponta a ponta com PI_DEMO_CONFIRM=FICTICIO, que passou em 12 de 12 no Chromium real. Esse ensaio usou banco isolado, volume próprio e duas JVMs, sem alterar o banco compartilhado da equipe.

## Auditoria de acessibilidade (T14)

A auditoria foi feita em 26/11/2026 por Davi Fraga e se refere a RF09/CA09 e RNF03. Avaliamos as telas de cadastro (geradora e coletora), de nova solicitação e de oportunidades (lista e detalhe), observando contraste, rótulos dos campos e navegação apenas por teclado. Usamos como referência a WCAG 2.1, nível AA, nos critérios 1.4.3 (texto, 4,5:1 ou 3:1 para texto grande), 1.4.11 (componentes e estados, 3:1), 1.3.1 e 3.3.2 (rótulos), 2.1.1 e 2.1.2 (teclado, sem armadilha) e 2.4.7 (foco visível). A WCAG serviu como referência para a auditoria; não fizemos uma avaliação completa de conformidade.

O ambiente foi o branch `feat/felipe/cep-mapa`, que tem as telas com CEP e mapa, rodando no perfil dev com seeds fictícios e um PostgreSQL 16 descartável em container próprio (porta 55432), sem uso do banco compartilhado. Usamos as contas `geradora@teste.com` e `coletora@teste.com` do seed e o Chromium automatizado (Playwright) em 1366×900 e 390×844. O contraste foi calculado pela fórmula de luminância relativa da WCAG sobre as cores computadas, e a navegação por teclado foi feita com Tab, anotando o elemento focado, o indicador de foco e se o foco se repetia.

| Tela | Contraste | Rótulos | Teclado |
| --- | --- | --- | --- |
| Cadastro geradora | 37 elementos de texto, nenhuma falha. **A borda dos campos (`#9bad9e` sobre `#ffffff`) tem 2,37:1 e falha no 1.4.11.** | Os 10 campos têm `<label for>`, e CEP e senha têm `aria-describedby` válido. | 21 paradas na ordem visual, com foco visível em todas e sem armadilha. O mapa ocupa 5 paradas e libera o foco. |
| Cadastro coletora | 41 elementos de texto, nenhuma falha. A borda tem a mesma falha (2,37:1). | Os 11 campos têm `<label for>`, incluindo o raio de atendimento. | 22 paradas, com o mesmo resultado. O CEP digitado pelo teclado preencheu endereço, cidade, UF e coordenadas e levou o foco para Endereço. |
| Nova solicitação | 57 elementos de texto, nenhuma falha; as mensagens de erro têm 8,16:1. **A borda dos campos sobre `#f5f7f3` tem 2,20:1 e o anel de foco `#c28b20` tem 2,78:1, ambos falhando no 1.4.11.** | Os 20 campos têm `<label>`, inclusive os itens dinâmicos (`itens0` a `itens2`). | 33 paradas, ciclo completo e foco visível. O envio sem localização é bloqueado com mensagem em `role="status"` e foco no CEP. |
| Oportunidades (lista e detalhe) | 21 elementos de texto, nenhuma falha. | Não há campos de formulário, e links e botões têm texto descritivo ("Ver e aceitar", "Aceitar esta coleta"). | 8 paradas na lista e 8 no detalhe; o botão de aceite pode ser alcançado e acionado pelo teclado. |

Em 390 px, nenhuma tela teve rolagem horizontal. Os botões de estilo suave ("Localizar pelo CEP", "Sair") têm fundo parecido com o da página, mas o texto identifica o componente e tem contraste suficiente, então registramos isso como observação e não como falha.

**Limitação de teclado no mapa.** O mapa recebe foco e pode ser deslocado, mas o ponto exato só era marcado com clique. A alternativa sem mouse era a busca pelo CEP, que depende de serviços externos (ViaCEP, Nominatim e Leaflet via unpkg). Quando o CEP não era encontrado ou esses serviços estavam fora do ar, latitude e longitude ficavam vazias em campos ocultos, e o servidor exige esses valores. Nesse caso, quem usa apenas o teclado não conseguia concluir o cadastro nem a solicitação.

**Mensagens de erro.** Os textos são claros e ficam junto do campo. Na nova solicitação, porém, o resumo "Revise os campos destacados abaixo" não usava `role="alert"`, os campos inválidos não recebiam `aria-invalid` nem `aria-describedby` apontando para a mensagem, e o foco voltava ao início da página depois do envio. O cadastro já usava resumo com `role="alert"`.

A auditoria de 26/11 gerou três recomendações, que foram implementadas em 27/11 (ver [reteste](#reteste-após-correções-27112026)):

1. Escurecer a borda dos campos e a cor do anel de foco até pelo menos 3:1 contra `#ffffff` e `#f5f7f3`.
2. Oferecer uma alternativa por teclado à marcação no mapa, por exemplo campos de latitude e longitude visíveis quando o CEP falhar ou a marcação do centro do mapa por uma tecla.
3. Na nova solicitação, aplicar `role="alert"` ao resumo, `aria-invalid` e `aria-describedby` aos campos com erro e mover o foco para o resumo depois do envio.

Nessa auditoria não avaliamos leitor de tela real (NVDA ou VoiceOver), ampliação de 200% e reflow além de 390 px, as demais telas do sistema nem ferramentas automáticas como Lighthouse e axe. As capturas de tela estão em `docs/evidencias/acessibilidade-20261126/`: [cadastro geradora](evidencias/acessibilidade-20261126/cadastro-geradora-desktop.png) ([390 px](evidencias/acessibilidade-20261126/cadastro-geradora-390px.png)), [cadastro coletora](evidencias/acessibilidade-20261126/cadastro-coletora-desktop.png) ([390 px](evidencias/acessibilidade-20261126/cadastro-coletora-390px.png), [CEP por teclado](evidencias/acessibilidade-20261126/cadastro-coletora-cep-teclado.png)), [nova solicitação](evidencias/acessibilidade-20261126/nova-solicitacao-desktop.png) ([390 px](evidencias/acessibilidade-20261126/nova-solicitacao-390px.png), [sem localização](evidencias/acessibilidade-20261126/nova-solicitacao-erro-sem-mapa.png), [erros do servidor](evidencias/acessibilidade-20261126/nova-solicitacao-erros.png)), [oportunidades](evidencias/acessibilidade-20261126/oportunidades-desktop.png) ([390 px](evidencias/acessibilidade-20261126/oportunidades-390px.png)) e [detalhe](evidencias/acessibilidade-20261126/oportunidade-detalhe-desktop.png).

### Reteste após correções (27/11/2026)

As correções foram feitas no branch `fix/davi/acessibilidade-t14` e testadas no mesmo ambiente da auditoria (perfil dev, PostgreSQL descartável e Chromium automatizado a 1366 px).

| Problema de 26/11 | Correção | Resultado do reteste |
| --- | --- | --- |
| Borda dos campos com 2,37:1 e 2,20:1 | Em `app.css`, a borda de `input`, `select` e `.map` passou de `#9bad9e` para `#6f8574` | 3,97:1 sobre `#ffffff` e 3,69:1 sobre `#f5f7f3`: **aprovado** (1.4.11) |
| Anel de foco com 2,78:1 | Em `app.css`, o `:focus-visible` passou de `#c28b20` para `#a87410` | 4,06:1 sobre branco, 3,77:1 sobre a página e 3,42:1 sobre `#e4eee5`: **aprovado** (1.4.11 e 2.4.7) |
| Mapa sem alternativa por teclado | Uma alteração de Miguel passou a oferecer latitude e longitude manuais em `<details>`, que se abrem quando o CEP, a geocodificação ou o mapa falham. Além disso, em `seletor-localizacao.js`, Enter ou Espaço com o mapa em foco marca o centro; o `app.css` mostra uma mira no centro enquanto o mapa tem foco, e a ajuda das duas telas explica o atalho | Na nova solicitação e no cadastro de coletora, chegamos ao mapa com Tab, posicionamos com as setas e `+`, e o Enter preencheu latitude e longitude, mostrou o marcador e anunciou o status. O Espaço também marcou o ponto sem rolar a página, e o raio da coletora foi desenhado. A marcação não depende mais do CEP: **aprovado** (2.1.1) |
| Erros da nova solicitação sem associação | Em `nova.html`, o resumo recebeu `role="alert"` e `tabindex="-1"`, e os campos com erro recebem `aria-invalid="true"` e `aria-describedby` apontando para a mensagem; o `validar-itens.js` move o foco para o resumo | No envio com peso 0 e quantidade 0, o foco foi para o resumo, e só `pesoEstimadoKg` e `itens0.quantidade` receberam `aria-invalid` e `aria-describedby`, com as mensagens localizadas pelo id. A localização marcada foi mantida. Latitude e longitude manuais vazias recebem `aria-describedby` com a ajuda e o erro: **aprovado** (3.3.1 e 1.3.1) |

Criamos dois testes automatizados: `SolicitacaoControllerTest.errosFicamAssociadosAosCamposParaLeitorDeTela`, escrito antes da correção (falhou primeiro e passou depois dela), e `coordenadasAusentesFicamAssociadasAAjudaEAoErro`, criado depois que as coordenadas manuais foram integradas. A rodada completa com `.\mvnw.cmd -B verify spotless:check` terminou com BUILD SUCCESS, 250 unitários e 97 IT, sem falhas, erros ou ignorados.

O atalho do mapa depende do Leaflet carregado do unpkg. Se ele não carregar, as coordenadas manuais continuam disponíveis tanto para mouse quanto para teclado. As capturas do reteste são [mapa por teclado na nova solicitação](evidencias/acessibilidade-20261127/mapa-teclado-enter.png), [mapa por teclado no cadastro de coletora](evidencias/acessibilidade-20261127/cadastro-coletora-mapa-teclado.png) e [erros associados](evidencias/acessibilidade-20261127/nova-solicitacao-erros-aria.png).

### Revisão do atalho de teclado do mapa (30/11/2026)

Nesta revisão, o atalho Enter/Espaço passou a cancelar uma busca de CEP ou de geocodificação que ainda estivesse em andamento antes de marcar o centro do mapa. Assim, uma resposta que chegue atrasada não sobrescreve o ponto escolhido pelo teclado.

O `.\mvnw.cmd -B verify spotless:check` foi aprovado com **261 testes unitários + 99 de integração = 360**, sem falhas, erros ou ignorados. Também escrevemos quatro cenários temporários em Node (Enter e Espaço, com ViaCEP ou Nominatim pendente), que falharam antes da correção e passaram depois. Esses cenários ficaram em `target/` e não fazem parte do build.

No Chromium real, seis verificações passaram: Enter no mapa do cadastro; Espaço sem rolar a página; resposta atrasada do CEP sem sobrescrever o ponto nem o foco; coordenadas manuais com os serviços externos bloqueados; login e acesso ao formulário protegido; e rejeição do formulário pelo servidor, com foco no resumo e associação ARIA nos campos de peso e quantidade. O teste usou um PostgreSQL 16 descartável na porta 15436 e a aplicação local na porta 18086, sem acesso ao banco comum. No cenário de concorrência, as respostas do ViaCEP e do Nominatim foram interceptadas para controlar o atraso.

As evidências estão em [verificação](evidencias/revisao-pr26-20261130/verificacao.json), [cenários do navegador](evidencias/revisao-pr26-20261130/browser.json), [mapa](evidencias/revisao-pr26-20261130/mapa-teclado.png) e [erros](evidencias/revisao-pr26-20261130/erros-aria.png). Nesta rodada, atualizamos somente o PDF de Design.

## Próximo ensaio entre computadores

A segunda máquina do ensaio será a de Felipe, que também foi escolhida como futura anfitriã do PostgreSQL. Rafael vai operar o banco, e Felipe vai cuidar das cópias e da recuperação. A transferência ainda não aconteceu. O T15 continua pendente até fazermos o teste real: registrar em uma máquina e consultar na outra, enviar e recuperar um arquivo e confirmar que uma origem não autorizada é bloqueada. Todas as massas de dados novas serão fictícias, sem dados pessoais reais.

## Rodada de coordenação e Design — 26/11/2026

O `verify spotless:check` terminou com BUILD SUCCESS e **248 unitários + 97 IT = 345**, sem falhas, erros ou ignorados, usando JDK 21, Docker e Testcontainers descartável. O resumo está em [testes-java.json](evidencias/design-homologacao-20261126/testes-java.json).

No navegador real, o [fluxo integrado](evidencias/design-homologacao-20261126/fluxo-integrado/resultado.json) passou em **12/12** verificações e o [fluxo de homologação](evidencias/design-homologacao-20261126/homologacao/resultado.json) passou em **10/10**. O fluxo de homologação cobriu coletora fictícia, solicitação criada antes da aprovação, rejeição sem documentos, upload, análise, reprovação com motivo, correção e reenvio, aprovação, alerta retroativo e acesso ao próprio documento e ao de outra empresa. Nesse ensaio bloqueamos o HTTPS externo para testar o cadastro por coordenadas manuais sem CDN e sem CEP. Os dois aplicativos locais usaram um banco isolado na porta 15432.

A [reprodução anterior](evidencias/design-homologacao-20261126/reproducao-download-500.json) passou em nove casos, mas encontrou um HTTP 500 no download feito por quem não era a coletora dona. Depois da correção, os dois controllers passaram a responder 404 vazio, e dois testes específicos e o E2E final confirmaram que o acesso é negado sem entregar o arquivo.

Treze testes Node cobrem seis casos de configuração do ensaio e sete do seletor de localização, incluindo a concorrência entre CEP e geocodificação, a invalidação das coordenadas e a alternativa manual quando um serviço externo falha. Como rodam em Node, eles não entram na contagem Java de 345.

## Revisão dos casos de uso e da tela de equipamentos (02/12/2026)

Em 02/12 revisamos o diagrama de casos de uso e a tela de equipamentos para descarte, seguindo as orientações da disciplina de Design.

O diagrama geral agora tem 19 casos, com uma ação por elipse. Identificar material, classificar material e solicitar descarte passaram a ser três casos ligados à geradora. Os recortes de [acesso e descarte](uml/casos-uso-descarte.png) e de [coleta e homologação](uml/casos-uso-coleta-homologacao.png) complementam a visão geral e facilitam a leitura no PDF. Os casos que dependem um do outro estão ligados por setas `<<precede>>`, e a destruição de mídia usa `<<extend>>`. Os casos independentes ficam ligados diretamente ao ator.

Na tela, os dados da solicitação e os equipamentos para descarte ganharam nomes diferentes. Cada linha representa um equipamento ou um grupo de equipamentos iguais. O formulário começa com uma linha e aceita até 20, e as ações de adicionar e remover funcionam também sem JavaScript. O peso de cada linha considera todas as unidades dela, e o peso total da coleta continua sendo uma estimativa separada.

| Critério e cenário | Resultado observado |
| --- | --- |
| CA02/CA03: smartphones, tablets, impressoras, scanners e monitores | Cinco grupos criados na mesma solicitação e exibidos no detalhe com identificação, categoria, quantidade e peso, usando dados fictícios. |
| CA02/CA09: remover uma linha intermediária | As outras identificações foram mantidas, e os nomes e IDs foram renumerados sem duplicação. |
| CA02/CA09: quinta linha incompleta | O servidor recusou o envio, as cinco linhas e seus valores foram preservados e a mensagem ficou associada ao fieldset do grupo. Nenhuma solicitação nova foi gravada. |
| CA09: uso sem JavaScript | Adicionar e remover por POST preservaram os dados, e essas ações intermediárias não gravaram solicitações. |
| Limite técnico de 20 linhas | O botão de adicionar fica desabilitado no limite, e um POST com índice 20 foi recusado com HTTP 400 antes de gravar qualquer dado. |
| CA09: Enter em campo de texto | Durante a revisão encontramos uma regressão: o Enter removia a primeira linha. O teste falhou com e sem JavaScript; depois da correção, os dois casos preservaram os dois grupos. A correção tornou "Criar" o primeiro botão de envio do formulário, e com JavaScript os botões auxiliares passam a ser type=button. |
| CA09: teclado, largura e verificação automática | Adicionar uma linha pelo teclado levou o foco para o novo grupo, a tela em 390 px não teve rolagem horizontal e o axe não apontou violações automáticas no formulário dinâmico. |
| CA09: zoom nativo do navegador em 200% | Com o zoom em 200%, verificamos o cadastro de geradora e de coletora, o login e a nova solicitação; nenhum controle ficou fora da largura e não houve rolagem horizontal nessas telas. |

Seguimos TDD nessa mudança. A primeira rodada de testes MVC falhou nos quatro comportamentos esperados (uma linha inicial, adicionar, remover e rejeitar índice acima do limite), e a rodada final desses testes aprovou 29 testes MVC. No navegador real, nove verificações passaram, além de dois casos da regressão do Enter e quatro de zoom, que não entram no total Java. As evidências estão em [browser.json](evidencias/feedback-design-20261202/browser.json), [Enter antes](evidencias/feedback-design-20261202/enter-antes.json), [Enter depois](evidencias/feedback-design-20261202/enter-depois.json), [axe](evidencias/feedback-design-20261202/axe.json) e [zoom](evidencias/feedback-design-20261202/zoom-nativo.json).

O ambiente foi local e descartável, com perfil dev, PostgreSQL 16 em 127.0.0.1:15438 e a aplicação em 127.0.0.1:18088, sem banco comum nem dados pessoais reais.

Ao final da revisão, `.\mvnw.cmd -B verify spotless:check` foi aprovado com **271 testes unitários + 99 de integração = 370**, sem falhas, erros ou ignorados. Os 29 testes MVC já estão incluídos nesse total. As contagens foram lidas dos XML do Surefire e do Failsafe e estão em [verificacao.json](evidencias/feedback-design-20261202/verificacao.json).

## Limitações dos testes

Alguns pontos ainda não foram testados ou foram testados só em parte:

- **Dois computadores:** as duas instâncias do aplicativo foram executadas no mesmo Windows, e não em computadores diferentes. Na época do ensaio não havia uma segunda máquina disponível, o firewall não foi configurado por falta de privilégio de administrador e o IP do anfitrião mudou durante o trabalho. Por isso o T15 continua parcial.
- **VPS:** a VPS escolhida pela equipe ainda não foi configurada nem testada.
- **Backup:** não fizemos cópia fora do anfitrião, e o ensaio de backup e restauração não foi repetido no fechamento de 24/11. Os 6,233 s medidos valem para aquele ensaio local e não servem como meta de recuperação, retenção ou failover.
- **Acessibilidade:** não testamos com leitor de tela real nem com o Lighthouse. O zoom de 200% e o axe foram verificados apenas nas telas citadas na revisão de 02/12, e os erros sintéticos de item incompleto ainda não têm associação ARIA completa.
- **Serviços externos:** ViaCEP, Nominatim e o Leaflet via unpkg foram bloqueados ou interceptados em alguns cenários, então os testes não medem a disponibilidade desses serviços.
- **Ambiente:** todos os resultados vêm de execuções locais, e não de um CI remoto.
