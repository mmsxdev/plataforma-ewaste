# Roteiro de coordenação e estudo — Miguel

Planejamento feito em 26/11/2026. A entrega é em 05/12/2026 às 23h59 e a apresentação em 07/12/2026. Presença e avaliação individual seguem o documento oficial da disciplina.

Em 01/12/2026 recuperamos este planejamento do commit `4af2487`. As datas abaixo são o plano original. Até essa revisão não havia registro do estudo nem do ensaio individual do Miguel, então o que ele fizer será anotado na tabela de registro mais abaixo.

## Trilha principal no portal

Portal: https://ensino-ewaste.rohnelt.dev . Acesso confirmado em 26/11/2026. A senha não fica no repositório.

| Dia | Atividade | O que preparar para mostrar que aprendeu |
| --- | --- | --- |
| 26/11 | Primeira das seis camadas, na ordem do portal | Resumir a responsabilidade da camada e apontar um exemplo real no repositório. |
| 27/11 | Segunda camada, na ordem do portal | Explicar entradas, saídas e a comunicação com a camada anterior. |
| 28/11 | Terceira camada, na ordem do portal | Seguir um requisito até a persistência e localizar um teste. |
| 29/11 | Quarta camada, na ordem do portal | Explicar autenticação, autorização e uma rejeição por regra. |
| 30/11 | Quinta camada, na ordem do portal | Relacionar o fluxo implementado aos diagramas e contratos. |
| 01/12 | Sexta camada, na ordem do portal | Explicar o caminho completo e seus limites sem consultar o código. |

A ordem do portal vale mais que esta tabela. A terceira coluna traz perguntas de revisão, e não os títulos das aulas.

## Aprofundamento do foco até 03/12

Revisar as aulas 0, 1 e 7 indicadas pela equipe, com atenção a arquitetura, segurança, login e UML. A ideia é revisar as aulas 0 e 1 em 02/12 e, em 03/12, a aula 7 e um ensaio geral.

1. **Arquitetura:** explicar o monólito modular e a comunicação entre módulos pelos pacotes `api` e por IDs. Usar `docs/arquitetura.md`, `docs/contratos.md`, `src/main/java/br/com/ewaste/` e `ArquiteturaTest`.
2. **Login e identidade:** seguir `UsuarioController` → Spring Security → `IdentidadeService` e localizar o BCrypt e o bloqueio de contas inativas. Conferir `SecurityConfig`, `AcessoIT` e `IdentidadeIT`.
3. **Autorização:** distinguir estar autenticado, ter o papel certo e ser dono do recurso. Explicar por que esconder um link não protege o documento de outra coletora. Usar `HomologacaoControllersTest`, os controllers de homologação e o ensaio de navegador da homologação.
4. **UML e transações:** mostrar `classes.puml`, `sequencia.puml` e `sequencia-homologacao.puml` e apontar onde acontecem a publicação do evento, o commit e o consumo em `AlertaAoHomologar` com `REQUIRES_NEW`.
5. **Decisão de design:** justificar por que mantivemos os módulos, usamos PostgreSQL e arquivos compartilhados e separamos a conta da aplicação da conta de operador. Saber diferenciar o ambiente local testado, a restauração feita no PC do Felipe e a VPS, que ainda não foi validada.

Perguntas de ensaio: quem decide se uma coletora está apta? Por que uma aprovação pode gerar oportunidade de um pedido antigo? O que acontece fora do raio? Como evitar que uma resposta atrasada de CEP sobrescreva a localização? Por que o download fora do escopo retorna 404? Qual teste confirma cada resposta?

## Guia curto de ensaio individual

Seguir o [roteiro individual de testes](testes.md#roteiro-individual) usando este exemplo do foco do Miguel.

1. **História:** RF01 / CA01 em [requisitos.md](requisitos.md), cadastrar a empresa e autenticar a conta. Um cadastro válido grava empresa e usuário de uma vez, com senha em BCrypt.
2. **UML:** mostrar os casos separados “Cadastrar empresa” e “Autenticar conta” em [casos-uso.puml](uml/casos-uso.puml), explicando a diferença entre o cadastro e a entrada com credenciais, e a relação Empresa–Usuario em [classes.puml](uml/classes.puml).
3. **Código:** seguir [UsuarioController](../src/main/java/br/com/ewaste/usuario/web/UsuarioController.java) → [CadastroService](../src/main/java/br/com/ewaste/usuario/servico/CadastroService.java). Localizar a transação, a codificação da senha e a publicação de `EmpresaCadastradaEvent`, e conferir a configuração do BCrypt em [SecurityConfig](../src/main/java/br/com/ewaste/shared/security/SecurityConfig.java).
4. **Decisão:** explicar por que empresa e usuário são criados na mesma transação e por que guardar o hash BCrypt permite verificar a senha sem conseguir recuperá-la em texto. Explicar também a diferença entre publicar o evento dentro da transação e consumi-lo depois do commit.
5. **Teste:** localizar `cadastroPersisteEmpresaUsuarioBCryptEEvento` e `cadastroDaColetoraCriaHomologacaoPendenteAposCommit` em [CadastroIT](../src/test/java/br/com/ewaste/usuario/CadastroIT.java). Ao rodar em um ambiente de testes isolado, anotar o comando, a data e o resultado. Os resultados anteriores em [testes.md](testes.md) são das rodadas da equipe, e não do ensaio do Miguel.

## Registro quando ocorrer

Preencher depois de cada atividade, sem senhas, credenciais ou dados reais. O que não foi feito fica em branco.

| Data e atividade realizada | História / UML / código / decisão explicados | Teste, comando e resultado observado | Evidência e dificuldade a revisar |
| --- | --- | --- | --- |
| | | | |

## Cobranças da coordenação

Combinamos cobranças em 30/11, 02/12 e 04/12, às 14h de Brasília. O canal principal é presencial e o Discord fica como alternativa (o servidor e o canal ainda não foram definidos). Os textos abaixo servem de apoio para essas conversas.

| Dia | Texto de apoio para falar ou encaminhar |
| --- | --- |
| 30/11 | Pessoal, vamos conferir as entregas de hoje. Cada um mostra o PR ou arquivo da sua parte, o teste que rodou e o que ainda está travado. Precisamos deixar os contratos e a documentação coerentes com o código. |
| 02/12 | Pessoal, hoje precisamos fechar os diagramas e conferir o fluxo integrado. Cada um mostra como sua parte aparece na UML e qual teste comprova o comportamento. Vamos registrar os impedimentos e quem resolve cada um. |
| 04/12 | Pessoal, vamos fazer a conferência final: PDFs, código, evidências e roteiro da apresentação. Confiram a própria parte e ensaiem a explicação. A entrega é amanhã até 23h59; precisamos validar o acesso à pasta da professora. |

A contribuição de cada pessoa é registrada pelo que ela apresentar e pelos links e evidências que entregar, e não só pelo nome no organograma.
