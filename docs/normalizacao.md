# Apresentação dos relatórios acadêmicos

Em 24/11/2026, a equipe definiu que os relatórios seguiriam a ABNT, com capa, folha de rosto (também chamada de contracapa) e sumário. A identificação usada é Grupo 01, Engenharia de Software, 4º período, turma 1, sem números de matrícula. Os nomes dos integrantes estão no documento da equipe.

Os cinco relatórios têm capa, folha de rosto com a natureza do trabalho, resumo, abstract, sumário montado a partir dos títulos e das páginas reais, corpo técnico, referências e, quando necessário, apêndices. A capa não entra na contagem de páginas. As folhas são contadas a partir da folha de rosto, mas o número só aparece a partir do texto. Os relatórios não trazem assinatura, nota nem banca.

O gerador usa papel A4, margens de 3 cm em cima e à esquerda e de 2 cm embaixo e à direita, fonte Arial 12 no corpo do texto e espaçamento de 1,5. Tabelas, códigos e legendas usam um tamanho menor, igual em todo o documento. As referências e a natureza do trabalho usam espaçamento simples, e os títulos seguem uma numeração hierárquica. Os arquivos Markdown continuam sendo a fonte do conteúdo técnico, e a exportação para PDF não altera o código nem executa os testes de novo.

Os títulos sem numeração, como REFERÊNCIAS e APÊNDICE, ficam centralizados. Figuras e tabelas recebem numeração sequencial, com o título acima e a fonte abaixo. Uma tabela longa não precisa caber inteira na mesma página que a legenda: ela pode continuar na página seguinte, repetindo o cabeçalho. Depois de exportar, conferimos visualmente os títulos, a primeira linha de cada tabela, a continuidade entre páginas e as fontes, principalmente nos pontos em que a paginação mudou.

Cada referência deve continuar ligada a uma afirmação feita no texto. A formatação foi feita pela equipe e ainda passará pela avaliação dos professores. Não recebemos um modelo institucional próprio nem o endereço da pasta de submissão. Os diagramas largos aparecem no PDF em uma visão geral, e o arquivo PNG original fica disponível para leitura em detalhe. No caso do banco de dados, o dicionário em texto traz todos os atributos.

## Fontes consultadas em 24/11/2026

- ASSOCIAÇÃO BRASILEIRA DE NORMAS TÉCNICAS. **ABNT NBR 14724:2024: Informação e documentação — Trabalhos acadêmicos — Apresentação**. Versão corrigida em 1 abr. 2025. Disponível na [UFES](https://engenhariaedesenvolvimentosustentavel.ufes.br/sites/engenhariaedesenvolvimentosustentavel.ufes.br/files/field/anexo/abnt_nbr_14724.pdf).
- UNIVERSIDADE FEDERAL DO ESPÍRITO SANTO. **Normalização**. Orientações sobre NBR 14724:2024, NBR 10520:2023 e NBR 6023:2025. Disponível em: https://biblioteca.ufes.br/normalizacao.
- UNIVERSIDADE FEDERAL DO ESPÍRITO SANTO. **Normas**. Identificação da NBR 6027:2012 para sumário. Disponível em: https://sibpesquisa.ufes.br/normas.html.

## Revisão complementar de 26/11/2026

Nesta revisão seguimos a NBR 10520:2023 para as chamadas autor-data, escritas com maiúsculas e minúsculas, e a NBR 6028:2021 para o resumo e as palavras-chave. Siglas e nomes próprios mantêm a grafia original, como AVL e PostgreSQL. As demais palavras-chave começam com letra minúscula, são separadas por ponto e vírgula e terminam em ponto. Sempre que o conteúdo mudar, a extensão dos resumos deve ser conferida de novo, considerando a recomendação de 150 a 500 palavras para trabalhos acadêmicos e relatórios técnicos.

Nas referências de artigos, o negrito fica no nome do periódico. O texto do artigo RSA que usamos é a cópia disponibilizada por um dos autores. Mantivemos os dados bibliográficos que já estavam na referência e usamos `[S. l.]` para o local de publicação, que não foi identificado, para não confundir o endereço do autor com o local da publicação. As observações sobre a revisão ficam neste guia e não entram na lista de referências dos relatórios.

Fontes conferidas na revisão de 26/11/2026:

- ASSOCIAÇÃO BRASILEIRA DE NORMAS TÉCNICAS. **ABNT NBR 10520:2023: Informação e documentação — Citações em documentos — Apresentação**. Texto disponibilizado pela Universidade Federal Fluminense: https://mccicm.uff.br/wp-content/uploads/sites/79/2026/03/ABNT_NBR_10520_-2023_Informacao-e-documentacao-%E2%80%94-Citacoes-em-documentos.pdf. Acesso em: 26 nov. 2026.
- ASSOCIAÇÃO BRASILEIRA DE NORMAS TÉCNICAS. **ABNT NBR 6028:2021: Informação e documentação — Resumo, resenha e recensão — Apresentação**. Texto disponibilizado pela Universidade Federal da Paraíba: https://www.ufpb.br/secretariado/contents/documentos/2021_ABNT6028Resumo.pdf. Acesso em: 26 nov. 2026.
- UNIVERSIDADE FEDERAL DE VIÇOSA. **Normalização de trabalhos acadêmicos**. Orientações de apresentação atualizadas para NBR 14724:2024: https://bbt.caf.ufv.br/wp-content/uploads/2025/11/Normalizacao-de-trabalhos-academicos-2025-UFV.pdf. Acesso em: 26 nov. 2026.
- UNIVERSIDADE FEDERAL DO CEARÁ. **Revista de Ciências Sociais: submissão**. Orientação para título do artigo sem destaque e nome do periódico destacado: https://periodicos.ufc.br/revcienso/about/submissions. Acesso em: 26 nov. 2026.
- RIVEST, Ronald L.; SHAMIR, Adi; ADLEMAN, Leonard. A method for obtaining digital signatures and public-key cryptosystems. **Communications of the ACM**, [S. l.], v. 21, n. 2, p. 120-126, 1978. Cópia disponibilizada pelo autor: https://people.csail.mit.edu/rivest/Rsapaper.pdf. Acesso em: 26 nov. 2026.

### Fonte da disciplina ainda não conferida diretamente

Davi acrescentou a referência à apostila de Luciano Lima, **Árvores balanceadas: AVL vs. rubro-negras**, com data `[2026]`, 14 páginas e citações das páginas 3 e 5. Mantivemos essa referência como ele a escreveu. Como o arquivo da apostila não está no repositório, ainda não conseguimos conferir o título, a autoria, a extensão, a data estimada e o conteúdo das páginas citadas. Esses dados ficam **não verificados diretamente** até que a equipe confira a fonte original.

## Reprodução

Os cinco relatórios foram gerados a partir dos arquivos Markdown da pasta docs/ na revisão final de 01/12/2026. As páginas do sumário são calculadas durante a geração, e não digitadas à mão. Os hashes das fontes e dos diagramas estão no manifesto docs/pdf/fontes-sha256.json.

Em 02/12/2026, depois do feedback da disciplina de Design, atualizamos somente o `design-software.pdf`. Separamos os casos de uso, deixamos os recortes dos diagramas legíveis, explicamos melhor a solicitação e os grupos de equipamentos e incluímos os testes e as capturas de tela atuais. Para isso usamos uma cópia temporária do gerador anterior, sem restaurar a pasta `tools/`. Os outros quatro PDFs não foram alterados. As novas fontes e imagens também estão registradas no mesmo manifesto.
