# Requisitos e escopo do PI 2026-2

Fonte normativa acadêmica: Faculdade SENAI FATESG, **PI2026-2 ENG4-T1**, 9 páginas, semestre 2026-2. As páginas abaixo são físicas, contadas a partir da capa. Este documento registra requisitos; a comprovação está em [testes](testes.md) e [rastreabilidade](rastreabilidade.md).

## Problema, usuários e limites

Dificuldade de identificar locais e materiais aceitos, registrar o descarte e acompanhar sua situação (PDF, pp.1–3). O protótipo conecta geradoras a pontos de recebimento e coletoras e organiza os materiais e solicitações. A base existente é B2B: usuário responsável representa empresa GERADORA ou COLETORA; ADMIN é perfil reservado; a homologação dispõe de envio/análise/aprovação/reprovação, enquanto suspensão não tem ação na interface; administração de pontos e financeiro não estão completos nesta entrega. Os professores confirmaram esse recorte em 24/11/2026; o PDF original não exige CNPJ nem exclui pessoas físicas. A origem da confirmação está em [equipe.md](equipe.md), sem modificar a fonte oficial.

Preservamos Java 21, Spring Boot 3.5.16, Thymeleaf e PostgreSQL 16. Homologação, roteamento por raio, PDFs operacionais e monetização simulada são decisões anteriores, não requisitos mínimos do documento oficial. Mapa cartográfico, pagamentos, IA, publicação na internet e aplicativo nativo não são obrigações. A consulta textual de pontos atende ao objetivo de localizar informações sem depender de um provedor de mapas.

## Requisitos funcionais e histórias

| ID / PDF | História e comportamento | Critérios de aceitação |
| --- | --- | --- |
| RF01 / pp.2–3 | Como responsável, quero cadastrar minha empresa e autenticar minha conta. | CA01: cadastro válido grava empresa/usuário atomicamente, senha BCrypt; duplicidade/credencial inválida recusada; conta inativa não entra. |
| RF02 / p.2 | Como geradora, quero identificar materiais, tipo, quantidade e peso ao solicitar descarte. | CA02: todo novo item informado, com ou sem ponto, exige identificação; material nomeado e categoria válida aparecem após persistência; quantidade/peso inválidos são recusados; itens legados sem identificação continuam legíveis. |
| RF03 / pp.2–3 | Como geradora, quero classificar materiais em categorias. | CA03: Informática, Telefonia, Eletrodoméstico, Mídia de armazenamento, Bateria e Outro são consistentes no formulário, enum e banco. |
| RF04 / p.3 | Como usuário, quero consultar pontos ativos por cidade e categoria. | CA04: consulta informa nome, local, materiais e horário; filtros retornam apenas compatíveis; lista vazia tem mensagem; dados do banco passam pela AVL. |
| RF05 / p.3 | Como geradora, quero iniciar uma solicitação a partir de um ponto consultado. | CA05: ponto/categoria seguem para o formulário; ponto inativo ou incompatível é recusado; solicitação persistida referencia o ponto escolhido. Registro legado sem ponto é preservado. |
| RF06 / p.3 | Como geradora, quero acompanhar situação e histórico. | CA06: detalhe apresenta estado e eventos da própria solicitação; outra geradora não acessa; conclusão mantém a linha do tempo. |
| RF07 / p.3 | Como geradora, quero corrigir informações antes da execução. | CA07: dona pode editar descrição e identificação dos itens somente em ABERTA; outra empresa e estados posteriores são recusados; categoria, quantidade, local e ponto já roteados não são alterados por essa edição. |
| RF08 / p.3 | Como usuário, quero acessar somente dados autorizados. | CA08: papéis e propriedade restringem solicitações/documentos/evidências; logout e formulários usam proteção CSRF. |
| RF09 / p.3 | Como usuário, quero navegar de forma simples e acessível. | CA09: rótulos e mensagens compreensíveis, navegação por teclado, apresentação em tela pequena e alternativa textual ao mapa; validação de acessibilidade registrada, sem alegação automática de conformidade. |
| RF10 / decisão existente | Como coletora vencedora, quero aceitar, agendar, registrar retirada/destinação e concluir. | CA10: primeira coletora apta assume; transições inválidas recusadas; conclusão exige coleta, destinação e todas as mídias declaradas. |

## Clareza do cadastro após o feedback de Design (02/12/2026)

Uma solicitação reúne os equipamentos de uma mesma coleta. Cada linha de `SolicitacaoItem` identifica um equipamento ou grupo de equipamentos iguais; não é um cadastro de peças que compõem outro resíduo. Identificação é o nome/descrição do equipamento, e categoria é a classificação ampla já existente no sistema. Por exemplo: smartphones em Telefonia; tablets, impressoras, scanners e monitores em Informática. Esses exemplos não criam novos valores do enum ou novas tabelas.

CA02/CA09 complementares: a tela inicia com um grupo e permite adicionar/remover grupos, até o limite técnico de 20, também por ações intermediárias sem JavaScript e sem persistência. Os cinco tipos do exemplo podem ocupar cinco linhas na mesma solicitação. Uma linha parcialmente preenchida é recusada e seus dados permanecem para correção; linhas totalmente vazias continuam ignoradas. Peso de cada grupo abrange todas as unidades dessa linha, não é peso por unidade. O peso total declarado da coleta permanece separado; esta revisão não introduz equivalência automática com a soma dos grupos.

O diagrama de casos de uso separa identificar material, classificar material e solicitar descarte, ligados à geradora. Também separa cadastro/autenticação, aceite/agendamento, etapas do rastreio e decisões de homologação. Casos encadeados seguem o segundo ponto do feedback: o ator liga-se ao primeiro caso e uma seta `<<precede>>` leva ao seguinte (cadastrar empresa → autenticar conta; aceitar → agendar → registrar retirada → registrar destinação → concluir; enviar documento → solicitar análise). Registrar destruição de mídia estende a retirada (`<<extend>>`) apenas quando a solicitação declara mídias. Estar em elipses distintas não implica telas ou cadastros independentes; o detalhe do fluxo continua nos diagramas de atividades e sequência.

## Regras de negócio

- RN01: e-mail normalizado e CNPJ não podem duplicar; cadastro de ADMIN não é público.
- RN02: identidade autenticada, perfil e empresa proprietária devem ser verificados em operações privadas.
- RN03: ponto escolhido deve estar ativo e aceitar a categoria; falha não cria solicitação parcial.
- RN04: solicitação segue ABERTA → ACEITA → AGENDADA → COLETADA → CONCLUIDA; ABERTA pode ser cancelada/expirada conforme domínio existente.
- RN05: descrição/identificação só podem ser corrigidas pela geradora dona enquanto ABERTA. Alteração do que já foi roteado requer fluxo próprio futuro.
- RN06: quantidade e peso devem ser positivos e respeitar precisão persistida. Mídias declaradas precisam estar totalmente registradas antes da conclusão.
- RN07: só a coletora vencedora altera a coleta; só a geradora dona baixa documentos. Documentos são simulados e não têm validade legal.

## Requisitos não funcionais

| ID | Exigência/decisão e critério verificável |
| --- | --- |
| RNF01 | Segurança (PDF p.3): BCrypt, autorização por papel e propriedade, CSRF; testes de rejeição. Segredos fora do Git. |
| RNF02 | Integridade: Flyway aditivo, FK/check/unique, transações e controle de concorrência; rollback não deixa operação parcial. |
| RNF03 | Usabilidade/acessibilidade (PDF p.3): CA09, sem presumir atendimento por existir HTML responsivo. |
| RNF04 | Reprodutibilidade (PDF p.5): comandos, versões, configuração e dados fictícios documentados. |
| RNF05 | Operação da equipe (decisão aprovada): PostgreSQL e uploads compartilhados, modo team sem migração automática e sem credenciais padrão. Endereço real e ensaio em duas máquinas pendentes. |
| RNF06 | Recuperação (PDF p.4): política de backup incluindo banco e arquivos, metas RTO/RPO justificadas e restauração medida; metas não são resultado obtido. |

## Confirmações e inconsistências de origem preservadas

Registro de 24/11/2026: os professores confirmaram as interpretações, inclusive grupo de cinco, recorte B2B, fluxo de coleta e abrangência da AVL integrada. Não foram fornecidas novas rubricas detalhadas para substituir o que consta no documento. [Equipe e decisões](equipe.md) registra a origem dessas informações.

1. Apresentação: a p.7 do PDF diz **07/12/2025** e a p.8 **07/12/2026**. O calendário adotado é **07/12/2026**, por decisão da equipe; a fonte contraditória permanece preservada.
2. Controle: a p.7 diz **25/12/2026 e 02/12/2026**. A equipe confirmou essas datas literalmente. **25/12 permanece posterior à entrega**, sem substituição por uma data presumida; não tratamos esse ponto como pergunta ainda sem resposta.
3. Grupo: a p.8 exige 3–4 integrantes e lista grupos com cinco. O Grupo 01 de cinco integrantes foi aceito pelos professores; a regra e a lista originais não foram alteradas.
4. A equipe mantém B2B, o modo de coleta e uma AVL própria recebendo dados do banco na consulta de pontos, conforme confirmação geral dos professores. Os recursos adicionais herdados não passam a ser mínimos obrigatórios.
5. A equipe adotou **ABNT com capa, folha de rosto (contracapa) e sumário**. A estrutura de pastas da p.6 é sugestão; manter organização equivalente. PDFs acadêmicos em docs/pdf são distintos dos modelos operacionais src/main/resources/pdf. O link da pasta compartilhada de submissão ainda não foi fornecido.

Prazo adotado: execução 23/11/2026 a 05/12/2026; entrega até **23h59 de 05/12/2026**, confirmada pela equipe. Avaliação geral registrada na fonte: 50% grupo/50% individual; ausência desconta 10% individual. Não inventamos fórmula adicional, notas ou rubricas docentes não transcritas. Não enviamos mensagens aos professores nem submetemos o trabalho.

## Referência

FACULDADE SENAI FATESG. **Projeto Integrador 2026-2: Engenharia de Software, 4º período**. Goiânia, 2026. 9 p. Documento fornecido à equipe, arquivo PI2026-2 ENG4-T1.pdf.

## Homologação preservada do domínio B2B

RN08 (decisão de negócio existente): coletora envia Licença ambiental e Cadastro IBAMA válidos e solicita análise; ADMIN aprova ou reprova com motivo. A aprovação permite aptidão e alerta retroativo apenas para solicitações ainda ABERTAS dentro do raio e sem alerta anterior. Reprovação permite correção/reenvio. Critério de aceite: upload → análise → aprovação → oportunidade retroativa; negativa por documento inválido/ausente, reprovação/reenvio e proteção de arquivo de outra coletora. Suspensão na interface permanece fora do implementado. Evidências de serviço/controller em `HomologacaoServiceTest`, `HomologacaoControllersTest`, `FluxoHomologacaoIT` e `AlertaAoHomologarTest`; resultados de execução ficam em testes.md.
