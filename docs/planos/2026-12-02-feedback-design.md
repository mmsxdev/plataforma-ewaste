# Aplicação do feedback de Design — 02/12/2026

Autorização: solicitação de Miguel para aplicar o feedback do professor enviado em imagem. O nome do arquivo exibido é `Davi-consideracoes.pdf`; o material recebido nesta conversa é a imagem, não o PDF original completo. Esta revisão não declara aprovação posterior do professor.

## Escopo e decisão

1. Separar os casos de uso compostos: uma ação por elipse, incluindo identificar material, classificar material e solicitar descarte, todos associados à geradora. Rever cadastro/autenticação, aceite/agendamento, rastreio e homologação. Não usar `include` como seta de ordem temporal.
2. Esclarecer o fluxo real: uma solicitação reúne equipamentos ou grupos de equipamentos iguais para a mesma coleta. Cada `SolicitacaoItem` representa uma dessas linhas; não representa uma peça pertencente a outro resíduo. Identificar e classificar acontecem nesse formulário, sem inventar um cadastro independente que não existe no protótipo.
3. Substituir três linhas fixas por uma inicial e ações de adicionar/remover, com limite técnico de 20 linhas e validação no servidor. Funcionar também sem JavaScript por ações intermediárias que não persistem solicitações.
4. Explicar identificação, categoria, quantidade e peso do grupo. Smartphone, tablet, impressora, scanner e monitor podem ocupar cinco linhas. As categorias existentes são preservadas; não há migration ou troca de banco. Peso da linha considera todas as suas unidades; peso total declarado da coleta permanece separado, sem criar silenciosamente uma regra de soma.

## Divisão e arquivos

- `design_feedback_form`: formulário/controller web, template, JS/CSS e testes correspondentes. TDD antes da implementação; preservar CSRF, propriedade e dados após rejeição.
- `design_feedback_uml`: `docs/uml/casos-uso.puml`/PNG e referências aos rótulos nos roteiros. Renderizar e conferir visualmente.
- Arquiteto líder: revisão dos diffs, guias/requisitos/arquitetura/testes e evidências; fluxo real no navegador; regeneração somente do PDF de Design e atualização do manifesto; publicação revisável.

## Critérios de aceite

- Nenhuma elipse agrega atividades distintas por barra, enumeração ou “e”. Identificar, classificar e solicitar são três casos distintos ligados ao mesmo ator.
- Uma geradora consegue cadastrar os cinco grupos do exemplo na mesma solicitação e consultá-los no detalhe, com identificações, categorias, quantidades e pesos corretos.
- Adicionar/remover preserva campos e mantém índices/IDs/labels/ARIA coerentes; linha incompleta e excesso de linhas não chegam à persistência.
- O fluxo sem JS adiciona/remove linhas sem criar dados; envio final continua protegido e validado.
- Navegador verifica sucesso, rejeição com preservação dos dados, teclado, tela pequena e zoom. Testes específicos, regressão Java e formatação aprovados, com contagens reais.
- PNG e páginas afetadas do PDF legíveis, sumário/destinos e hashes conferidos. Preservar os outros quatro PDFs e as evidências históricas.

## Sequência de entrega

Testes específicos vermelhos → implementação web e UML em paralelo → integração/revisão → testes e navegador → guias e evidências reais → PDF de Design → commit/push e PR. A branch parte do #35 enquanto ele aguarda integração; a dependência deve ficar explícita, sem forçar merge ou enviar diretamente à main.
