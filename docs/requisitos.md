# Requisitos e escopo do PI 2026-2

A fonte acadêmica deste trabalho é o documento **PI2026-2 ENG4-T1** da Faculdade SENAI FATESG, com 9 páginas, referente ao semestre 2026-2. As páginas citadas abaixo são as páginas físicas, contadas a partir da capa. Este documento reúne os requisitos do protótipo. Os testes que os verificam estão descritos em testes.md, e a ligação entre cada requisito e suas evidências está em rastreabilidade.md.

## Problema, usuários e limites

O problema tratado é a dificuldade de identificar locais e materiais aceitos, registrar o descarte e acompanhar a situação de cada pedido (PDF, pp. 1–3). O protótipo conecta empresas geradoras a pontos de recebimento e a coletoras, e organiza os materiais e as solicitações. A base que já existia é B2B: o usuário responsável representa uma empresa GERADORA ou COLETORA, e ADMIN é um perfil reservado. A homologação permite envio, análise, aprovação e reprovação de documentos, mas a suspensão ainda não tem ação na interface. A administração de pontos e o módulo financeiro não estão completos nesta entrega.

Os professores confirmaram esse recorte em 24/11/2026, e essa confirmação está registrada em equipe.md. O PDF original não exige CNPJ e também não exclui pessoas físicas.

Mantivemos Java 21, Spring Boot 3.5.16, Thymeleaf e PostgreSQL 16. Homologação, roteamento por raio, PDFs operacionais e monetização simulada vieram de decisões anteriores da equipe e não são requisitos mínimos do documento oficial. Mapa cartográfico, pagamentos, inteligência artificial, publicação na internet e aplicativo nativo também não são obrigatórios. A consulta textual de pontos atende ao objetivo de localizar informações sem depender de um provedor de mapas.

## Requisitos funcionais e histórias

| ID / PDF | História e comportamento | Critérios de aceitação |
| --- | --- | --- |
| RF01 / pp.2–3 | Como responsável, quero cadastrar minha empresa e autenticar minha conta. | CA01: um cadastro válido grava a empresa e o usuário na mesma transação, com a senha protegida por BCrypt. Cadastros duplicados e credenciais inválidas são recusados, e uma conta inativa não consegue entrar. |
| RF02 / p.2 | Como geradora, quero identificar os materiais, com tipo, quantidade e peso, ao solicitar o descarte. | CA02: todo novo item informado exige identificação, tenha ou não um ponto escolhido. O nome do material e uma categoria válida aparecem depois de gravados. Quantidade ou peso inválidos são recusados, e itens antigos sem identificação continuam legíveis. |
| RF03 / pp.2–3 | Como geradora, quero classificar os materiais em categorias. | CA03: as categorias Informática, Telefonia, Eletrodoméstico, Mídia de armazenamento, Bateria e Outro são as mesmas no formulário, no enum e no banco. |
| RF04 / p.3 | Como usuário, quero consultar pontos ativos por cidade e categoria. | CA04: a consulta mostra nome, local, materiais aceitos e horário de cada ponto. Os filtros retornam apenas pontos compatíveis, uma lista vazia exibe uma mensagem, e os dados vindos do banco passam pela árvore AVL. |
| RF05 / p.3 | Como geradora, quero iniciar uma solicitação a partir de um ponto consultado. | CA05: o ponto e a categoria escolhidos seguem para o formulário. Um ponto inativo ou incompatível com a categoria é recusado, e a solicitação gravada referencia o ponto escolhido. Solicitações antigas sem ponto continuam válidas. |
| RF06 / p.3 | Como geradora, quero acompanhar a situação e o histórico das minhas solicitações. | CA06: o detalhe mostra o estado e os eventos da própria solicitação, outra geradora não consegue acessá-lo e a conclusão mantém a linha do tempo. |
| RF07 / p.3 | Como geradora, quero corrigir informações antes da execução da coleta. | CA07: a empresa dona pode editar a descrição e a identificação dos itens somente enquanto a solicitação está ABERTA. Tentativas de outra empresa e edições em estados posteriores são recusadas. Categoria, quantidade, local e ponto já roteados não mudam com essa edição. |
| RF08 / p.3 | Como usuário, quero acessar somente os dados aos quais tenho direito. | CA08: papéis e propriedade restringem o acesso a solicitações, documentos e evidências, e o logout e os formulários usam proteção CSRF. |
| RF09 / p.3 | Como usuário, quero navegar de forma simples e acessível. | CA09: rótulos e mensagens compreensíveis, navegação por teclado, boa apresentação em tela pequena e alternativa textual ao mapa. Registramos a validação de acessibilidade que fizemos, mas não declaramos conformidade com normas de acessibilidade. |
| RF10 / decisão existente | Como coletora vencedora, quero aceitar, agendar, registrar a retirada e a destinação e concluir a coleta. | CA10: a primeira coletora apta que aceita assume a coleta, e transições inválidas são recusadas. A conclusão exige a coleta registrada, a destinação e todas as mídias declaradas. |

## Cadastro de equipamentos na solicitação

Uma solicitação reúne os equipamentos de uma mesma coleta. Cada linha de `SolicitacaoItem` identifica um equipamento ou um grupo de equipamentos iguais, e não um cadastro das peças que compõem outro resíduo. A identificação é o nome ou a descrição do equipamento, e a categoria é a classificação ampla que o sistema já usava. Por exemplo, smartphones ficam em Telefonia, enquanto tablets, impressoras, scanners e monitores ficam em Informática. Esses exemplos não criam novos valores no enum nem novas tabelas.

Como complemento aos critérios CA02 e CA09, a tela começa com um grupo e permite adicionar ou remover grupos até o limite técnico de 20. Essas ações intermediárias também funcionam sem JavaScript e não gravam nada no banco. Os cinco tipos do exemplo podem ocupar cinco linhas na mesma solicitação. Uma linha preenchida pela metade é recusada, e os dados digitados continuam na tela para correção, enquanto linhas totalmente vazias são ignoradas. O peso de cada grupo corresponde a todas as unidades daquela linha, e não ao peso de uma unidade. O peso total declarado da coleta continua sendo um campo separado, e o sistema não o compara automaticamente com a soma dos grupos.

No diagrama de casos de uso, identificar material, classificar material e solicitar descarte são três casos distintos, todos ligados à geradora. O diagrama também separa o cadastro da autenticação, o aceite do agendamento, as etapas do rastreio e as decisões de homologação. Quando os casos acontecem em sequência, optamos por ligar o ator apenas ao primeiro caso e usar uma seta `<<precede>>` até o caso seguinte. Isso ocorre em três cadeias: cadastrar empresa → autenticar conta; aceitar → agendar → registrar retirada → registrar destinação → concluir; e enviar documento → solicitar análise. Registrar a destruição de mídia é uma extensão da retirada (`<<extend>>`) e só acontece quando a solicitação declara mídias. Casos em elipses diferentes não representam telas ou cadastros separados, e o fluxo detalhado aparece nos diagramas de atividades e de sequência.

## Regras de negócio

- RN01: o e-mail normalizado e o CNPJ não podem se repetir, e o cadastro de ADMIN não é público.
- RN02: em operações privadas, o sistema verifica a identidade autenticada, o perfil e a empresa proprietária.
- RN03: o ponto escolhido precisa estar ativo e aceitar a categoria. Se a verificação falhar, nenhuma solicitação parcial é criada.
- RN04: a solicitação segue ABERTA → ACEITA → AGENDADA → COLETADA → CONCLUIDA. Enquanto está ABERTA, ela pode ser cancelada ou expirar, conforme o domínio existente.
- RN05: a descrição e a identificação só podem ser corrigidas pela geradora dona enquanto a solicitação está ABERTA. Alterar o que já foi roteado exigirá um fluxo próprio no futuro.
- RN06: quantidade e peso devem ser positivos e respeitar a precisão gravada no banco. Todas as mídias declaradas precisam estar registradas antes da conclusão.
- RN07: só a coletora vencedora altera a coleta, e só a geradora dona baixa os documentos. Os documentos são simulados e não têm validade legal.

## Requisitos não funcionais

| ID | Exigência ou decisão e critério verificável |
| --- | --- |
| RNF01 | Segurança (PDF p.3): senhas com BCrypt, autorização por papel e por propriedade e proteção CSRF, com testes de rejeição. Os segredos ficam fora do Git. |
| RNF02 | Integridade: migrações Flyway apenas aditivas, chaves estrangeiras, restrições CHECK e UNIQUE, transações e controle de concorrência. Um rollback não deixa nenhuma operação pela metade. |
| RNF03 | Usabilidade e acessibilidade (PDF p.3): seguem o CA09. Não consideramos o requisito atendido apenas porque o HTML é responsivo. |
| RNF04 | Reprodutibilidade (PDF p.5): comandos, versões, configuração e dados fictícios ficam documentados. |
| RNF05 | Operação da equipe (decisão aprovada): o PostgreSQL e os arquivos enviados são compartilhados. O modo team não executa migrações automáticas nem usa credenciais padrão. O endereço real da máquina anfitriã e o teste em dois computadores ainda estão pendentes. |
| RNF06 | Recuperação (PDF p.4): política de backup que inclui banco e arquivos, metas de RTO e RPO justificadas e restauração com tempo medido. As metas são objetivos definidos pela equipe, e não resultados já alcançados. |

## Confirmações e divergências do documento oficial

Em 24/11/2026, os professores confirmaram nossas interpretações: grupo de cinco integrantes, recorte B2B, fluxo de coleta e uso da AVL integrada à consulta de pontos. Não recebemos rubricas mais detalhadas além do que já consta no documento. Essas confirmações estão registradas em equipe.md.

O documento oficial tem algumas divergências internas, e adotamos as seguintes decisões:

1. Apresentação: a p.7 indica **07/12/2025** e a p.8 indica **07/12/2026**. A equipe adotou **07/12/2026**.
2. Controle: a p.7 indica **25/12/2026 e 02/12/2026**. A equipe confirmou essas datas como estão escritas, mesmo com **25/12 sendo posterior à entrega**.
3. Grupo: a p.8 pede de 3 a 4 integrantes, mas lista grupos com cinco. Os professores aceitaram o Grupo 01 com cinco integrantes.
4. Mantivemos o recorte B2B, o modo de coleta e uma AVL própria que recebe dados do banco na consulta de pontos, conforme a confirmação dos professores. Os recursos adicionais herdados de versões anteriores não passam a ser requisitos mínimos.
5. Adotamos o formato **ABNT com capa, folha de rosto (contracapa) e sumário**. A estrutura de pastas da p.6 é uma sugestão, e mantivemos uma organização equivalente. Os PDFs acadêmicos em docs/pdf são diferentes dos modelos de documentos operacionais em src/main/resources/pdf.

A execução do projeto foi de 23/11/2026 a 05/12/2026, com entrega até **23h59 de 05/12/2026**. Segundo o documento, a avaliação é 50% em grupo e 50% individual, e a ausência desconta 10% da nota individual. Não acrescentamos fórmulas, notas ou rubricas além das que constam no documento.

## Referência

FACULDADE SENAI FATESG. **Projeto Integrador 2026-2: Engenharia de Software, 4º período**. Goiânia, 2026. 9 p. Documento fornecido à equipe, arquivo PI2026-2 ENG4-T1.pdf.

## Homologação de coletoras

RN08 (decisão de negócio existente): a coletora envia a Licença ambiental e o Cadastro IBAMA válidos e solicita análise, e o ADMIN aprova ou reprova com um motivo. Com a aprovação, a coletora se torna apta e recebe alertas retroativos apenas das solicitações que ainda estão ABERTAS, dentro do raio e sem alerta anterior. Em caso de reprovação, a coletora pode corrigir e reenviar os documentos.

Critério de aceite: o caminho upload → análise → aprovação → oportunidade retroativa funciona; documento inválido ou ausente é recusado; a reprovação e o reenvio funcionam; e uma coletora não consegue acessar os arquivos de outra. A suspensão pela interface ainda não foi implementada. Os testes de serviço e de controller estão em `HomologacaoServiceTest`, `HomologacaoControllersTest`, `FluxoHomologacaoIT` e `AlertaAoHomologarTest`, e os resultados da execução estão em testes.md.
