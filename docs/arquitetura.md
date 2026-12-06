# Arquitetura

O sistema é um monólito modular em Spring Boot: há um único deploy, e o código é dividido em módulos com um dono cada, dentro dos pacotes de `br.com.ewaste`.

- As telas são renderizadas no servidor com Thymeleaf. Usamos o Leaflet no seletor de localização dos cadastros, com a opção de digitar a localização manualmente. Os pontos são consultados em uma lista textual. O contador de notificações não funciona nesta entrega.
- Cada módulo expõe aos outros apenas o pacote `api`, que contém interfaces e records. O teste `ArquiteturaTest` verifica essa regra.
- A criação, o roteamento e o rastreio das solicitações usam eventos de domínio definidos em `shared/events`. Esses eventos são publicados com `ApplicationEventPublisher` dentro da transação e consumidos com `@TransactionalEventListener` depois do commit. Os contratos já preveem notificações e cobrança, mas essas extensões não foram implementadas por completo.
- A segurança é definida por prefixo de rota: `/geradora/**`, `/coletora/**` e `/admin/**`, cada um restrito ao perfil correspondente.
- O banco é PostgreSQL, com o esquema versionado pelo Flyway. O Hibernate apenas valida o esquema (`ddl-auto: validate`).

O fluxo principal é: a homologação libera a coletora → a geradora cria a solicitação → o roteamento alerta as coletoras aptas no raio → a primeira coletora aceita e agenda → a coleta e as mídias são registradas → os documentos (CDF, laudo e certificado) são emitidos → a geradora baixa os documentos no painel. A consulta textual de pontos faz parte do início da solicitação, e o mapa cartográfico não é obrigatório. A homologação tem telas para a coletora enviar documentos e pedir análise, e para o ADMIN aprovar ou reprovar. A suspensão não tem ação na interface, e o financeiro e as notificações ainda não têm interface completa.

## Adequação ao PI oficial

Para atender ao PI, acrescentamos a consulta textual de pontos em `/mapa`. Os pontos gravados no banco são carregados em uma árvore AVL, usada na busca e no percurso, e o resultado passa pelos filtros de cidade e categoria. Quando o usuário escolhe solicitar o descarte, o ponto e a categoria seguem para o formulário. O ponto informado e a coletora que assume a coleta pelo roteamento são conceitos diferentes. Solicitações antigas sem ponto continuam válidas. A identificação do material complementa o tipo, a quantidade e o peso sem criar um cadastro duplicado. A geradora pode corrigir a descrição e a identificação somente enquanto a solicitação está ABERTA, e os campos que alterariam o roteamento não podem ser editados. Os diagramas UML da pasta docs/uml representam o fluxo de solicitação e os limites dos componentes.

Nossas principais decisões foram as seguintes. Mantivemos o monólito modular e o PostgreSQL, porque eles atendem às exigências sem precisar reescrever o sistema. Usamos uma AVL própria na consulta de pontos para deixar visível a exigência de Estrutura de Dados II. Preservamos os campos antigos e acrescentamos colunas opcionais (nullable) na migração V600. Na V601, criamos uma Function de compatibilidade, uma Procedure de destinação que é de fato usada pelo sistema, uma View de acompanhamento e uma Trigger de auditoria técnica. A explicação e os limites desses recursos estão em banco-dados.md e sql-recursos.md.

### Solicitação e grupos de equipamentos

Revisamos a apresentação do formulário de solicitação sem mudar o modelo: `Solicitacao` continua com sua coleção de `SolicitacaoItem`. A solicitação representa a operação de coleta, e cada item gravado corresponde a um equipamento ou a um grupo de equipamentos iguais, com identificação, categoria, quantidade e peso do grupo. Não existe relação de pai e filho entre resíduos e peças. O formulário permite incluir e remover grupos e usa como exemplos smartphone, tablet, impressora, scanner e monitor, sem criar um catálogo duplicado.

As ações intermediárias de adicionar e remover linhas apenas devolvem o formulário e não acessam a persistência. O envio final continua sendo validado no servidor, com a geradora obtida da identidade autenticada e com proteção CSRF. O limite de 20 grupos é uma decisão técnica desta interface, e não uma exigência do PDF oficial. O banco e as migrações não foram alterados.

## Operação compartilhada e armazenamento

No perfil team, as instâncias locais da aplicação apontam para o mesmo PostgreSQL e usam `ArmazenamentoCompartilhado`, que grava os bytes e os metadados dos arquivos na tabela `arquivo_compartilhado` (V200). Nesse perfil, a mesma transação SQL pode incluir as referências e os bytes. Fora do perfil team, os arquivos continuam em disco e não participam do rollback do banco, e a importação de arquivos antigos precisa ser feita de forma explícita. Guardar arquivos no banco simplifica o compartilhamento e o backup do protótipo, mas aumenta o volume de dados, o WAL e o tempo de recuperação. Em uma escala maior, seria melhor avaliar um serviço de object storage. A solução não depende de SMB.

Somente o operador aplica as migrações do Flyway. O perfil team exige uma configuração privada, valida o esquema e não executa migrações. O HTTP fica local em cada computador, e apenas a conexão JDBC chega ao computador anfitrião autorizado. Os privilégios do papel técnico no banco não substituem a autorização do usuário final por empresa. A conexão entre duas máquinas e a política de rede ainda não foram testadas, por isso não afirmamos alta disponibilidade nem implantação pública.

## Privacidade e dados pessoais

| Dado e finalidade | Armazenamento | Quem deve acessar e como é protegido |
| --- | --- | --- |
| Nome e e-mail do responsável, para conta e autenticação | usuario | O próprio usuário autenticado e o administrador autorizado. Usamos unicidade, autorização e minimização, e não há lista pública de contas. |
| senha_hash, para verificar a senha | usuario | Apenas o serviço de identidade. A senha é guardada com BCrypt e nunca em texto; o hash não é uma criptografia reversível. |
| Telefone, endereço e localização, para contato e logística | empresa, solicitacao | A empresa dona, a coletora autorizada e a administração, conforme a função de cada um. É preciso controlar exportações e o acesso ao servidor e aos backups. |
| Fotos, números de série e documentos, usados como evidências | Referências em tabelas; os bytes ficam no PostgreSQL no perfil team e em disco fora dele | Donos autorizados, com verificação feita pelos serviços. Tipo, tamanho e conteúdo são validados, e os arquivos não ficam em uma pasta pública. A massa fictícia deve evitar rostos e dados pessoais. |
| Estados e auditoria, para acompanhamento e integridade | evento_rastreio, solicitacao_auditoria | Usuários autorizados e o operador. A conta SQL técnica registrada na auditoria não identifica uma pessoa, e a trilha pode ser alterada por um DBA. |

Mesmo em um sistema B2B, o nome, o e-mail e, em alguns casos, a localização e as imagens podem identificar pessoas naturais. A LGPD exige que o tratamento seja analisado conforme a finalidade e o contexto. A exceção para fins exclusivamente acadêmicos (art. 4º, II, b) ainda mantém a aplicação dos arts. 7º e 11. Usar dados fictícios no protótipo reduz a exposição, mas não nos permite afirmar que a lei deixa de se aplicar nem que o sistema está em conformidade jurídica completa.

A equipe confirmou que o uso é exclusivamente acadêmico, com dados fictícios, sem ambiente de produção e sem previsão de uso com pessoas reais. O prazo de retenção da massa de demonstração está na seção seguinte. Se o sistema passasse a usar dados reais, o que está fora do escopo atual, seria preciso definir antes as bases legais, o responsável pelo tratamento e o canal de atendimento. Também não consideramos que o simples cadastro represente consentimento. As decisões e responsabilidades da equipe estão em equipe.md.

A proteção na operação ainda depende da rede, das permissões do computador anfitrião, dos segredos e dos backups. O código não configura TLS, criptografia de volume ou firewall automaticamente, e os dados não ficam criptografados em repouso: guardar arquivos em BYTEA e senhas com hash não cumpre esse papel. O RSA didático apresentado em teoria-computacao.md é separado da proteção real do sistema.

Os contratos entre módulos estão descritos em contratos.md.

### Retenção da massa de demonstração

A massa de demonstração reúne contas, empresas, solicitações, eventos, evidências e PDFs, todos fictícios. Ela existe para desenvolver, avaliar e apresentar o PI, e essa finalidade termina com a avaliação. Por isso, a massa fica guardada até **31/12/2026** e é eliminada nessa data. O prazo cobre a entrega (05/12/2026), a apresentação (07/12/2026), e um eventual pedido de nova demonstração pelos professores.

| Onde está | O que eliminar | Responsável |
| --- | --- | --- |
| PostgreSQL team, na anfitriã em uso | Banco de demonstração, inclusive os bytes em `arquivo_compartilhado` | Rafael, operador do banco |
| Cópias de backup e bancos de ensaio de restauração | Todas as cópias da massa, sem esperar o rodízio de 7 diárias e 4 semanais | Felipe, responsável pelas cópias |
| Computadores dos integrantes | Bancos locais, `STORAGE_DIR`, `target/evidencias` e PDFs baixados | Cada integrante |

Permanecem no repositório o código, as migrações, os seeds fictícios e `docs/evidencias`. Essas evidências guardam contagens, hashes, resultados e capturas de tela com dados fictícios. Com os seeds, a demonstração pode ser recriada do zero sem guardar a massa antiga.

Se algum dado real for inserido por engano, como um e-mail, um telefone ou um rosto em foto, ele é apagado assim que for percebido, sem esperar o prazo. Cada eliminação é registrada em uma issue do repositório, com a data, o responsável e os locais apagados, sem copiar os dados.

O critério usa a LGPD como referência de projeto: o tratamento termina quando a finalidade é alcançada (art. 15, I), os dados são eliminados após o término do tratamento (art. 16) e o tratamento se limita ao necessário (art. 6º, III). Como a massa é fictícia, apresentamos esse critério como uma decisão de projeto, e não como declaração de conformidade. Os prazos para dados reais de conta, histórico e documentos dependeriam de base legal e das obrigações do setor, e ficam fora do escopo.

## Referências

BRASIL. **Lei nº 13.709, de 14 de agosto de 2018**. Disponível em: https://www.planalto.gov.br/ccivil_03/_ato2015-2018/2018/lei/l13709.htm. Acesso em: 23 nov. 2026.


## Validação da arquitetura nesta entrega

Em uma rodada anterior ao fechamento de 24/11/2026, o `verify` passou com 229 testes unitários e 91 de integração, sem falhas, erros ou testes ignorados. O teste E2E no Chrome confirmou 12 verificações com duas instâncias team no mesmo computador Windows: os dados gravados na instância A apareceram na B, um arquivo enviado foi recuperado na outra instância com a mesma integridade, e o CDF foi gerado e baixado na instância B. As seis imagens e o JSON estão em docs/evidencias, e os casos e critérios estão em testes.md. Os oito diagramas (UML, DER e organograma) foram renderizados em `docs/uml/*.png` a partir dos arquivos `.puml`.

O ensaio local de backup e restauração conferiu 19 tabelas (18 de domínio e infraestrutura, mais a flyway_schema_history), 3 arquivos e 19422 bytes, em 6,233 s. A restauração foi feita em um banco novo, que foi mantido, e não houve cópia para fora do computador. Esse ensaio cobre apenas o cenário local e não mede alta disponibilidade nem o RTO de um ambiente futuro. Naquele momento não havia uma segunda máquina nem configuração administrativa de firewall, então a rede entre dois computadores ainda não foi testada. Além disso, uma mudança do IP detectado não libera automaticamente o acesso dos colegas.

No fechamento de 24/11/2026, o `verify spotless:check` passou com 236 testes unitários e 95 de integração, e o E2E no Chromium passou em 12 de 12 verificações. As evidências atuais estão em `evidencias/fechamento-20261124/`: `testes-resumo.json`, com o resumo dos testes Java, e `resultado.json`, com o ensaio entre instâncias locais. O teste em rede entre dois computadores continua pendente.

## Anfitriã planejada e responsabilidades

A equipe aprovou a transferência do PostgreSQL para o computador de Felipe, mas ela ainda não foi feita. A instância atual, no computador de Miguel, continua em uso até que o backup e a restauração sejam feitos e que o acesso aos dados e arquivos seja testado em dois computadores. Rafael será o operador do banco, e Felipe ficará responsável pelas cópias e pela recuperação. O destino do backup fora da futura anfitriã ainda não foi definido, já que guardar as cópias apenas no computador de Felipe não conta como cópia externa. Os ensaios locais descritos na seção anterior foram feitos antes dessa mudança. Mais detalhes estão em equipe.md e implantacao.md.

## Homologação e recuperação de oportunidades

`HomologacaoColetoraController` e `AdminHomologacaoController` usam `HomologacaoService`. A coletora envia os documentos obrigatórios e pede análise, e o ADMIN aprova ou reprova com um motivo. O serviço e o domínio validam o estado e os documentos, e os downloads verificam perfil e propriedade. Ao aprovar, o sistema publica `ColetoraHomologadaEvent` dentro da transação. O `AlertaAoHomologar` recebe esse evento depois do commit e abre uma transação `REQUIRES_NEW`. Nela, confere a aptidão da coletora, busca as solicitações ABERTAS com `SolicitacaoConsulta.listarAbertas()`, filtra as que estão dentro do raio, grava os alertas que ainda não existem e publica `AlertasEnviadosEvent`. Assim, uma coletora aprovada depois da criação do pedido ainda pode receber a oportunidade. A ordem de execução entre listeners diferentes não é garantida.

Os diagramas de classes e de sequência da homologação, em docs/uml, representam essa implementação. A suspensão existe no domínio, mas não há um comando de suspensão na tela.
