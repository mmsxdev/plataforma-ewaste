# Fundamentos da Administração — E-Waste

## Introdução

Este documento reúne a parte administrativa do projeto integrador E-Waste, desenvolvido pelo Grupo 01 de Engenharia de Software (4º período, turma 1) da Faculdade SENAI FATESG. Seguindo as páginas 6 e 7 do enunciado oficial, apresentamos a marca do projeto, o planejamento estratégico (Missão, Visão e Valores), o organograma da equipe e a planilha de custos. A identidade e as funções foram aprovadas pela equipe em 24/11/2026.

## Marca: nome e logotipo

O nome escolhido é **E-Waste**, que já identificava o projeto desde o início, acompanhado da assinatura “resíduos com destino”. O logotipo aparece na página inicial do sistema (`src/main/resources/static/img/logo-ewaste.png`) e no cabeçalho dos documentos simulados em PDF (`src/main/resources/pdf/logo.png`). Como se trata de um trabalho acadêmico, não fizemos pesquisa nem pedido de registro da marca.

## Missão, Visão e Valores

- **Missão:** Facilitar o descarte responsável de eletrônicos, conectando empresas a pontos de recebimento e coletoras e tornando cada solicitação acompanhável.
- **Visão:** Ser uma referência acadêmica de solução simples e rastreável para organizar o descarte eletrônico na comunidade atendida.
- **Valores:** Responsabilidade ambiental, clareza das informações, proteção de dados, acessibilidade, colaboração e compromisso com evidências.

A Missão descreve o que o sistema faz hoje. A Visão é um objetivo de longo prazo e, por isso, fala em referência acadêmica, e não em liderança de mercado. Os Valores aparecem em decisões concretas do sistema: há uma alternativa em texto para quem não consegue usar o mapa, os documentos gerados são identificados como simulados e cada empresa só acessa os próprios dados. Os três textos são exibidos na página inicial do protótipo.

## Organograma: cargos, funções e hierarquia

A equipe é formada por Davi Fraga, Guilherme Gonçalves, Miguel Melo, Felipe Rohnelt e Rafael Camargo. Miguel ocupa a coordenação, e os demais integrantes respondem a ele, cada um à frente de uma área. O organograma gráfico está no Apêndice A, e a tabela abaixo detalha cargos, funções e a quem cada um responde.

| Cargo | Integrante | Principais funções | Responde a |
| --- | --- | --- | --- |
| Coordenação e Design de Software | Miguel Melo | Prazos, dependências e entrega; arquitetura, UML, autenticação e segurança. | Equipe |
| Produto, solicitações e Estrutura de Dados II | Davi Fraga | Requisitos e critérios de aceitação, solicitação, roteamento e árvore AVL. | Miguel Melo |
| Rastreabilidade, documentos e Teoria da Computação | Guilherme Gonçalves | Coleta, destinação, documentos simulados, histórico e demonstrações de lógica e criptografia. | Miguel Melo |
| Qualidade, armazenamento e recuperação | Felipe Rohnelt | Testes, arquivos compartilhados, backups, ensaios de restauração e servidor do banco. | Miguel Melo |
| Banco de Dados II, Administração e custos | Rafael Camargo | Operação do banco e das migrations, modelo e SQL, organograma, identidade e custos. | Miguel Melo |

A hierarquia é simples: Miguel coordena e os demais trabalham em suas áreas, revisando o trabalho uns dos outros em pares. Todos estudam o projeto completo. Na operação do banco, Rafael é o operador do banco e das migrations, e Felipe é o responsável pelas cópias de segurança e pela recuperação.

## Planilha de custos

A planilha está no arquivo `docs/custos.xlsx`, com fórmulas, e as premissas ficam em `docs/custos-premissas.csv`, que pode ser editado. Todos os valores estão em reais e são estimativas didáticas, feitas sem cotação; não correspondem a salários reais nem a despesas pagas. Mudando horas, taxa, consumo ou número de meses, os totais são recalculados pelas fórmulas, sem precisar editá-los à mão.

### Mão de obra

O desenvolvimento foi estimado em 80 horas de esforço total da equipe a uma taxa didática de R$120/h, o que dá R$9.600. Sobre esse valor aplicamos uma reserva de contingência de 10% (R$960), chegando a **R$10.560** de investimento inicial. Depois da entrega, o suporte operacional é estimado em 2 horas por mês a R$30/h, ou R$60 mensais.

### Infraestrutura

Usamos apenas ferramentas gratuitas e os computadores que os integrantes já possuem, por isso o custo adicional desses itens é zero (sem considerar a depreciação dos equipamentos). Os arquivos enviados ao sistema ficam guardados no próprio PostgreSQL, o que evita contratar um serviço de armazenamento separado no protótipo. Essa escolha aumenta o tamanho do banco e dos backups; se o volume de arquivos crescer, um armazenamento de objetos passaria a ser mais adequado.

### Operação mensal

| Item | Natureza | Cálculo | Valor mensal |
| --- | --- | --- | --- |
| Internet (rateio estimado) | Fixo | 1 mês × R$30 | R$30 |
| Reserva de armazenamento para backup | Fixo | 1 mês × R$10 | R$10 |
| Energia do servidor | Variável | 20 kWh × R$1/kWh | R$20 |
| Suporte operacional | Variável | 2 h × R$30/h | R$60 |
| **Total** | | | **R$120** |

### Custos fixos e variáveis

Os custos fixos são os que não dependem do uso do sistema: a internet e a reserva de armazenamento, que somam R$40 por mês, além das ferramentas e equipamentos, cujo custo adicional é zero. Os custos variáveis mudam conforme o uso e o esforço: as horas de desenvolvimento, a energia consumida pelo servidor e as horas de suporte, que somam R$80 por mês na operação.

### Resumo

| Componente | Valor |
| --- | --- |
| Desenvolvimento (80 h × R$120/h) | R$9.600 |
| Reserva de contingência (10%) | R$960 |
| Investimento inicial | R$10.560 |
| Operação mensal | R$120 |
| Total em três meses (investimento inicial + 3 × R$120) | **R$10.920** |

O investimento inicial entra uma única vez; nos meses seguintes soma-se apenas a operação.

## Conclusão

Com este trabalho definimos a identidade do E-Waste, com nome, logotipo, assinatura, Missão, Visão e Valores, e organizamos a equipe com uma coordenação e quatro áreas técnicas que se revisam entre si. A planilha de custos mostra que o protótipo pode ser desenvolvido com um investimento estimado de R$10.560 e mantido com R$120 por mês, aproveitando ferramentas gratuitas e equipamentos que a equipe já tem. Os valores são didáticos, mas ajudaram a entender como separar mão de obra, infraestrutura e operação, e custos fixos de variáveis.

## Referências

FACULDADE SENAI FATESG. **Projeto Integrador 2026-2: Engenharia de Software, 4º período**. Goiânia, 2026. p.6–7.
