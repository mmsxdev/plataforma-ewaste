# Equipe e responsabilidades

Esta seção apresenta a composição do grupo, as funções de cada integrante e as principais decisões que tomamos em conjunto durante o projeto. A divisão de funções foi definida pela equipe em 24/11/2026.

## Identificação acadêmica

Somos o Grupo 01 da turma 1 do 4º período de Engenharia de Software da Faculdade SENAI FATESG, no semestre 2026-2. Os integrantes são **Davi Fraga, Guilherme Gonçalves, Miguel Melo, Felipe Rohnelt e Rafael Camargo**. Em conjunto, definimos as funções descritas abaixo e aprovamos a identidade do projeto: o nome E-Waste, o logotipo que já usávamos, a assinatura “resíduos com destino” e a Missão, a Visão e os Valores apresentados no documento de Fundamentos da Administração.

## Funções e áreas principais de foco

| Integrante | Função principal | Responsabilidades e foco de estudo | Revisão cruzada principal |
| --- | --- | --- | --- |
| Miguel Melo | Coordenação e design de software | Organiza as dependências e as entregas, mantém a arquitetura, as histórias integradas e os diagramas UML e cuida de identidade, autenticação e segurança. | Revisa com Rafael a segurança, as permissões e a coerência dos relatórios. |
| Davi Fraga | Produto, solicitações e Estrutura de Dados II | Cuida dos requisitos e dos critérios de aceitação, da solicitação e do roteamento, e da integração do banco com a árvore AVL, demonstrando suas operações e limites. | Revisa com Guilherme as transições de estado, o histórico e as rejeições. |
| Guilherme Gonçalves | Rastreabilidade, documentos e Teoria da Computação | Cuida da coleta, da destinação, dos documentos simulados e do histórico, além da formalização lógica e da demonstração matemática de criptografia, que é separada da segurança real do sistema. | Revisa com Davi a sequência do fluxo e a ligação entre regras e testes. |
| Felipe Rohnelt | Qualidade, armazenamento e recuperação | Planeja e executa os testes, confere os arquivos compartilhados, faz as cópias de segurança e os ensaios de restauração e prepara o servidor do banco comum. | Revisa com Rafael o SQL, o backup e a recuperação, e com Miguel o ensaio integrado. |
| Rafael Camargo | Banco de Dados II, administração e custos | Opera o banco e executa as migrations aprovadas, confere o modelo, o SQL e os privilégios e mantém o organograma, a identidade e a estimativa de custos. | Revisa com Felipe a recuperação e com Miguel a arquitetura e a entrega. |

Miguel coordena os prazos e as dependências, e os outros quatro integrantes organizam suas frentes técnicas junto com ele. As decisões importantes de escopo e de entrega são tomadas em grupo. Combinamos que **todos devem estudar e saber explicar o fluxo completo do sistema**, e não só a própria parte. A divisão de módulos do código, descrita no README do repositório, continua valendo, e mudanças no módulo de um colega são combinadas com ele e feitas pelas interfaces públicas (pacotes `api`).

A tabela mostra como distribuímos as responsabilidades para o fechamento do projeto. Na avaliação individual, cada integrante deve conseguir explicar a sua contribuição e mostrar a relação entre requisito, modelagem, código e teste.

## Operação do banco e backups

**Rafael é o operador do banco e o responsável pelas migrations, e Felipe é o responsável pelas cópias de segurança e pelos ensaios de recuperação.** As credenciais de operador são diferentes das credenciais limitadas usadas pela aplicação e não ficam no repositório.

O banco PostgreSQL compartilhado começou no computador de Miguel. Primeiro escolhemos o computador de Felipe como novo servidor e, em 25/11/2026, decidimos usar uma VPS administrada por ele, na qual a equipe terá acesso apenas aos recursos do projeto. A restauração do backup no computador de Felipe funcionou localmente, mas a VPS, o acesso pela rede e a cópia de segurança externa ainda não foram concluídos. Por isso a instância de Miguel continua preservada até que a migração seja validada, e evitamos manter duas cópias do banco em uso ao mesmo tempo. Também levamos em conta que um backup guardado na mesma máquina que hospeda o banco não conta como cópia externa.

## Confirmações acadêmicas e entrega

Em 24/11/2026 os professores confirmaram as nossas interpretações do enunciado: grupo com cinco integrantes, recorte B2B, fluxo de coleta e árvore AVL integrada à consulta real de pontos.

A entrega final é até **05/12/2026 às 23h59** e a apresentação é em **07/12/2026**. O status report com a professora líder ficou para 02/12/2026.

Os relatórios seguem o modelo **ABNT, com capa, folha de rosto e sumário**, e trazem os nomes dos cinco integrantes e a identificação da turma.

## Dados e custos

O projeto tem uso apenas acadêmico. Contas, empresas, materiais e mídias são fictícios, **não há implantação em produção e não usamos dados pessoais reais**. Os dados de demonstração ficam guardados até 31/12/2026 e serão apagados nessa data, inclusive nas cópias de backup. Os responsáveis e os locais de armazenamento estão descritos no documento de arquitetura.

Para a estimativa de custos adotamos uma taxa didática de desenvolvimento de **R$120/h**, com 80 horas estimadas e reserva de 10%. O desenvolvimento fica em R$9.600 de base mais R$960 de reserva, totalizando **R$10.560**. A operação custa **R$120/mês** e, em um horizonte de três meses, o total do projeto chega a **R$10.920**. O suporte operacional é estimado em R$30/h. Esses valores são estimativas para fins didáticos, e não salários ou despesas reais. As fórmulas e as premissas estão na planilha `custos.xlsx` e no arquivo `custos-premissas.csv`.
