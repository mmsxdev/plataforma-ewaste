# Recursos SQL demonstráveis — Banco de Dados II

Esta parte atende às páginas 3 e 4 do enunciado `PI2026-2 ENG4-T1.pdf`. Os quatro recursos foram criados em `src/main/resources/db/migration/V601__recursos_academicos.sql`, que depende da V600. Não alteramos migrations antigas e não fazemos experimentos no banco comum da equipe.

## View: acompanhamento sem duplicar contagens

A view `vw_acompanhamento_solicitacao` reúne a solicitação, os nomes das empresas e do ponto, a quantidade de linhas e de itens, os documentos emitidos e a data do último evento. Cada agregação é feita em uma junção lateral separada, para que dois documentos de uma mesma solicitação não multipliquem a soma dos itens. A view usa `security_invoker=true`, recurso do PostgreSQL 16, e por isso não dá ao leitor privilégios que ele não tem nas tabelas de origem. Ela não separa os dados por proprietário, então a autorização por empresa continua sendo responsabilidade dos serviços autenticados. Os usuários SQL administrativos devem ficar restritos aos responsáveis pelo banco.

Consulta de leitura usada na demonstração, com dados fictícios:

```sql
SELECT solicitacao_id, status, ponto_nome, linhas_itens, quantidade_total,
       documentos_emitidos, ultimo_evento_em
FROM vw_acompanhamento_solicitacao
ORDER BY solicitacao_id;
```

## Function: compatibilidade do material

A função `ponto_aceita_tipo(BIGINT, VARCHAR)` retorna um booleano que indica se o ponto aceita a categoria de material. Só aceitam o material os pontos ativos que listam a categoria explicitamente em `tipos_aceitos`. Essa coluna guarda, em CSV, os nomes do enum `TipoResiduo`, por exemplo `INFORMATICA,TELEFONIA`. A comparação ignora espaços e diferenças entre maiúsculas e minúsculas. Categoria inexistente, ponto inexistente, valor NULL ou lista vazia fazem a função retornar falso, e a categoria `OUTRO` não funciona como curinga para qualquer material. A função é `STABLE` e executa com os privilégios de quem a chama.

```sql
SELECT id, nome, ponto_aceita_tipo(id, 'INFORMATICA'::varchar) AS aceita_informatica
FROM ponto_descarte;
```

## Stored Procedure: destinação atômica

A procedure `registrar_destinacao_pi(BIGINT, BIGINT, TEXT)` é chamada pelo método `RastreioService.registrarDestinacao`, depois das verificações de propriedade e de validação que o serviço já fazia. A procedure também aplica as regras de negócio por conta própria: a solicitação precisa estar em `COLETADA`, o ator precisa estar ativo, ter perfil `COLETORA` e pertencer à empresa que assumiu a coleta, e a descrição não pode ser vazia nem passar de 500 caracteres. Em seguida, ela bloqueia a solicitação com `FOR UPDATE`, verifica se já existe uma destinação e grava um único evento `DESTINADA`. Se duas chamadas chegarem ao mesmo tempo, o bloqueio faz com que uma espere a outra. Essa proteção vale para quem usa a procedure; um administrador que grave direto nas tabelas, fora do fluxo, não passa por ela.

A procedure não tem `COMMIT` interno e, por isso, participa da transação do serviço. Quando é chamada diretamente, os erros usam os SQLSTATE `22023` (descrição), `P0002` (solicitação inexistente), `23514` (estado ou duplicação) e `42501` (ator sem autorização). No fluxo web, a aplicação continua mostrando as mesmas mensagens de validação de antes. As credenciais SQL da aplicação não identificam a pessoa que fez login, então elas não devem ser repassadas a terceiros, e o servidor não deve ficar exposto à internet.

As chamadas que alteram dados foram demonstradas com Testcontainers, e não no banco comum:

```sql
-- IDs são criados pelo teste RecursosSqlIT, não valores reais da equipe:
-- CALL registrar_destinacao_pi(id_ficticio, usuario_ficticio, 'Reciclagem fictícia');
```

## Trigger: auditoria transacional de estado

A trigger `trg_auditar_status_solicitacao_pi` chama a função `auditar_status_solicitacao_pi()` sempre que `solicitacao.status` muda de fato. Ela grava em `solicitacao_auditoria` o estado anterior e o novo, a conta SQL, o identificador da transação e o instante da alteração. A auditoria não repete os eventos da linha do tempo, e regravar o mesmo estado não gera registro. Se a transação for desfeita, o registro de auditoria também é desfeito.

A conta SQL gravada é técnica e pode ser a mesma em várias instâncias, então ela sozinha não identifica o integrante nem o usuário que estava logado no aplicativo. Um administrador do banco também consegue alterar essa tabela, ou seja, ela não é uma trilha imutável. Por isso, o acesso a ela deve seguir a política de usuários e permissões da infraestrutura.

```sql
SELECT solicitacao_id, status_anterior, status_novo, usuario_banco,
       transacao_id, registrado_em
FROM solicitacao_auditoria
ORDER BY id;
```

## Testes dos recursos

A classe `src/test/java/br/com/ewaste/banco/RecursosSqlIT.java` tem cenários para os quatro recursos: compatibilidade de material, contagens com várias junções, destinação válida e inválida, concorrência e rollback da procedure e da auditoria. O teste sobe um PostgreSQL 16 descartável pela `TestcontainersConfiguration` e não usa a `DB_URL` do banco comum para preparar as tabelas. O TRUNCATE feito na preparação só é aceitável nesse ambiente descartável.

Para executar apenas esses testes:

```powershell
.\mvnw.cmd -B '-Dit.test=RecursosSqlIT' verify
```

Esse comando não substitui o `verify` completo, e os resultados que valem para a entrega são os registrados no documento de testes. A atomicidade e o isolamento demonstrados aqui se referem ao PostgreSQL. Arquivos em disco ou em uma pasta de rede não passam a fazer parte da mesma transação só porque o método usa `@Transactional`, e cada forma de armazenamento e de backup precisa documentar seus próprios limites.
