# Aplicação do feedback de Design — 02/12/2026

Plano para aplicar o feedback do professor de Design, recebido em 02/12. O feedback chegou para a equipe como imagem do arquivo `Davi-consideracoes.pdf`, e o Miguel pediu que ajustássemos o diagrama de casos de uso e a tela de solicitação.

## O que decidimos fazer

1. Separar os casos de uso compostos, deixando uma ação por elipse. Identificar material, classificar material e solicitar descarte passam a ser três casos ligados à geradora. Também revisamos cadastro e autenticação, aceite e agendamento, rastreio e homologação. O `include` não deve ser usado para indicar ordem no tempo.
2. Deixar claro na tela que uma solicitação reúne equipamentos, ou grupos de equipamentos iguais, para a mesma coleta. Cada `SolicitacaoItem` é uma dessas linhas, e não uma peça de outro resíduo. Identificar e classificar acontecem no próprio formulário; não vamos criar um cadastro separado que o protótipo não tem.
3. Trocar as três linhas fixas por uma linha inicial com botões de adicionar e remover, com limite de 20 linhas validado no servidor. O formulário também precisa funcionar sem JavaScript, e nesse caso adicionar ou remover linhas não grava a solicitação.
4. Explicar na tela os campos de identificação, categoria, quantidade e peso do grupo. Por exemplo, smartphone, tablet, impressora, scanner e monitor ocupam cinco linhas. As categorias continuam as mesmas, sem migration nem mudança no banco. O peso da linha vale para todas as unidades dela, e o peso total da coleta continua sendo um campo separado, sem soma automática.

Depois dessas mudanças, também encadeamos no diagrama os casos de uso que dependem uns dos outros, usando `<<precede>>` e `<<extend>>`.

## Divisão do trabalho

- Formulário: controller, template, JS, CSS e testes, com os testes escritos antes da implementação. O formulário deve manter o CSRF, a verificação de dono e os dados já preenchidos quando o envio é rejeitado.
- UML: `docs/uml/casos-uso.puml`, o PNG gerado e os nomes dos casos citados nos roteiros. A imagem precisa ser conferida depois de renderizada.
- Revisão final: diffs, guias, requisitos, arquitetura, testes e evidências, além do teste do fluxo no navegador. Só o PDF de Design será gerado de novo, junto com a atualização do manifesto.

## Quando consideramos pronto

- Nenhuma elipse junta ações diferentes com barra, lista ou "e". Identificar, classificar e solicitar são três casos ligados ao mesmo ator.
- Uma geradora consegue cadastrar os cinco grupos do exemplo na mesma solicitação e vê todos no detalhe com identificação, categoria, quantidade e peso corretos.
- Adicionar e remover linhas mantém o que já foi digitado e deixa índices, IDs, labels e atributos ARIA coerentes. Linha incompleta e excesso de linhas não chegam ao banco.
- Sem JavaScript, adicionar e remover linhas funciona sem gravar dados, e o envio final continua protegido e validado.
- No navegador, testamos envio com sucesso, rejeição mantendo os dados, uso só pelo teclado, tela pequena e zoom. Os testes específicos, a regressão Java e a formatação precisam passar, e anotamos as contagens reais.
- O PNG e as páginas alteradas do PDF ficam legíveis, com sumário, links internos e hashes conferidos. Os outros quatro PDFs e as evidências antigas não mudam.

## Ordem de execução

Primeiro escrevemos os testes que devem falhar. Depois fazemos o formulário e a UML em paralelo, juntamos e revisamos, rodamos os testes e o teste no navegador, atualizamos guias e evidências, geramos o PDF de Design e, por fim, fazemos commit, push e PR. A branch parte do #35, que ainda espera integração. Essa dependência fica indicada no PR, sem merge forçado e sem push direto na `main`.
