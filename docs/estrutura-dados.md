# Relatório técnico — Estrutura de Dados II

## 1 Introdução

O Projeto Integrador pede que uma árvore receba os dados vindos do banco antes de o sistema manipulá-los (Faculdade SENAI FATESG, 2026, p. 3). Para atender a essa exigência, escolhemos o fluxo de consulta pública dos pontos de coleta. Nem uma lista estática de exemplo nem os índices internos do PostgreSQL atenderiam à integração pedida.

## 2 Desenvolvimento

A implementação está nos arquivos `src/main/java/br/com/ewaste/mapa/dominio/ArvoreAvl.java`, `mapa/repositorio/PontoColetaRepository.java`, `mapa/servico/PontosColetaService.java`, `mapa/api/PontosColeta.java` e `PontoResumo.java`. Os demais caminhos são relativos ao pacote br/com/ewaste (E-Waste, 2026).

O repositório JDBC lê os registros da tabela `ponto_descarte`, e o serviço insere esses registros em uma **árvore AVL implementada por nós**, genérica e com chave Long id. A busca por ID é feita na árvore. A listagem percorre a árvore em ordem e aplica os filtros de cidade e de categoria para montar a consulta pública em `/mapa`. O caminho completo dos dados é: PostgreSQL, registros lidos, inserção na AVL, busca ou percurso, filtros e, por fim, a resposta renderizada com Thymeleaf. A árvore não substitui o SGBD nem funciona como um segundo banco de dados.

A AVL foi proposta por Adel'son-Vel'skii e Landis (1962). Ela é uma árvore binária de busca que guarda a altura em cada nó e mantém a diferença entre as alturas dos filhos em -1, 0 ou 1 depois do balanceamento. Quando essa diferença sai do limite, uma rotação simples ou dupla corrige a árvore (Lima, [2026], p. 3). Com o balanceamento, inserção e busca custam O(log n) (Lima, [2026], p. 5). O percurso em ordem custa O(n), e montar a árvore a partir de n linhas, inserindo uma por vez, custa O(n log n) com O(n) de memória. Como a chave é o ID e não a cidade, o filtro por cidade ou categoria durante o percurso continua sendo O(n). Por isso, o objetivo da AVL aqui não é ganhar desempenho em relação a uma consulta SQL com índice, e sim organizar os dados na aplicação e permitir a busca ordenada por ID.

As operações que podem ser demonstradas são `inserir`, `buscar`, `emOrdem` e `altura`. Como a chave é o ID, pontos com o mesmo nome continuam sendo registros distintos na árvore. Alterações feitas nos nós em memória não são gravadas no banco, que continua sendo a fonte oficial dos dados. Montamos a árvore a cada consulta para evitar um cache que ficasse desatualizado por tempo indeterminado. O custo de leitura e de memória dessa escolha é aceitável para um protótipo pequeno, mas, com um volume maior de dados, seria preciso pensar em paginação, índices e uma estratégia de cache.

Para a demonstração, seguimos este roteiro:

1. Inserir pontos fictícios no banco de demonstração.
2. Abrir a consulta em `/mapa` e conferir se o resultado corresponde ao que está no banco.
3. Aplicar os filtros de cidade e de categoria.
4. Localizar um ponto pelo ID e iniciar uma solicitação a partir dele.
5. Mostrar o teste de balanceamento, que insere os mesmos valores em ordens diferentes.

Os resultados dos testes e os nomes finais dos casos de teste estão no documento de testes do projeto (testes.md).

Os professores aceitaram o uso da árvore no fluxo integrado de consulta, como registrado no documento da equipe (equipe.md). Como a árvore é usada apenas para consulta, a interface não oferece remoção de nós.

## 3 Conclusão

A árvore AVL deixa explícito que os dados guardados no banco passam por uma estrutura em árvore antes de chegarem à consulta. No aplicativo, ela serve para organizar os pontos de coleta e permitir a busca ordenada por ID, com os custos e limites descritos no desenvolvimento. A avaliação final depende de examinar a implementação, executar os testes e acompanhar o fluxo real no sistema.

## Referências

ADEL'SON-VEL'SKII, G. M.; LANDIS, E. M. An algorithm for organization of information. **Doklady Akademii Nauk SSSR**, Moscou, v. 146, n. 2, p. 263-266, 1962. Disponível em: https://www.mathnet.ru/eng/dan/v146/i2/p263. Acesso em: 24 nov. 2026. Texto em russo; título traduzido conforme o catálogo Math-Net.Ru.

E-WASTE. **ArvoreAvl e fluxo de consulta de pontos**. Goiânia, 2026. Código-fonte em Java, diretório src/main/java/br/com/ewaste/mapa. Disponível em: https://github.com/mmsxdev/plataforma-ewaste. Acesso em: 26 nov. 2026.

FACULDADE SENAI FATESG. **Projeto Integrador 2026-2: Engenharia de Software, 4º período**. Goiânia, 2026. 9 p. Documento fornecido à equipe, arquivo PI2026-2 ENG4-T1.pdf.

LIMA, Luciano. **Árvores balanceadas**: AVL vs. rubro-negras. Goiânia: SENAI, [2026]. 14 p. Apostila da disciplina Estrutura de Dados II, aula 07.
