# Guia de uso e demonstração do E-Waste

Este guia mostra o que a interface do sistema oferece e como fazemos a demonstração. A configuração técnica está no [guia técnico](guia-tecnico.md), e os critérios e resultados dos testes estão em [testes.md](testes.md). Nos ensaios, use apenas empresas, pessoas e materiais fictícios.

## 1 Entrar e escolher o perfil

Na página inicial é possível consultar os pontos de coleta sem fazer login ou cadastrar uma empresa como geradora ou coletora. O cadastro pede os dados da empresa e do responsável, e o sistema valida CNPJ, e-mail, senha e localização. Uma empresa cadastrada como coletora só pode atuar depois de passar pela homologação. O perfil ADMIN não pode ser criado pelo cadastro público.

Depois do cadastro, faça login com a conta criada. Os usuários de exemplo (seeds) só existem no ambiente preparado para a demonstração; peça os dados ao operador e nunca use uma senha pessoal. A geradora tem acesso a solicitações e documentos, e a coletora, a oportunidades e coletas. Pelo menu Homologação, a coletora envia seus documentos e pede a análise, e o ADMIN, em Homologações, aprova ou reprova informando o motivo. Quando uma coletora é aprovada, o sistema gera alertas das solicitações que ainda estão abertas dentro do raio dela. As telas de financeiro e de notificações ainda não foram concluídas.

## 2 Consultar pontos e solicitar descarte

1. Abra **Pontos de coleta** (`/mapa`), informe cidade e categoria e consulte o local, o horário e os materiais aceitos. A consulta é feita em texto e não depende do mapa.
2. No ponto escolhido, clique em **Registrar solicitação para este ponto**. Se for preciso fazer login como geradora e a página não voltar para o ponto escolhido, refaça a consulta depois de entrar.
3. Confira o ponto e a categoria selecionados. Em **Equipamentos para descarte**, informe um equipamento, ou um grupo de equipamentos iguais, por linha. Use **Adicionar equipamento** para incluir outros grupos e **Remover** para tirar uma linha; esses botões também funcionam sem JavaScript e ainda não criam a solicitação. Por exemplo: smartphone (Telefonia), tablet, impressora, scanner e monitor (Informática), cada um na sua linha. Cada linha é um equipamento inteiro, e não uma peça de outro. Informe a categoria, a quantidade de unidades e o peso estimado de todas as unidades do grupo. Depois complete os dados da coleta, como o peso total estimado e a localização. Só registre mídias de armazenamento se elas fizerem parte dos dados fictícios preparados.
4. Envie o formulário. Se o ponto estiver indisponível ou não aceitar o material, o sistema mostra uma mensagem de erro e não grava nada. Corrija o material ou volte à consulta.
5. Na solicitação criada, confira a situação e o histórico. Escolher o ponto define o destino do material, mas isso não significa que uma coletora já aceitou o pedido: no modelo B2B, a solicitação continua sendo enviada às coletoras aptas dentro do raio.

Também é possível pedir a coleta no endereço da empresa, sem escolher um ponto, porque esse fluxo já existia no sistema. A entrega presencial no ponto não foi implementada; os professores confirmaram que o fluxo de coleta atende ao que foi pedido.

## 3 Corrigir e acompanhar

A geradora dona da solicitação pode corrigir a descrição e a identificação dos itens enquanto ela está **ABERTA**. Essa edição não altera categoria, quantidade, local nem ponto, que já foram usados no roteamento. Depois que uma coletora aceita, a edição é recusada. O acesso é verificado no servidor, e não só pela exibição dos botões, então uma empresa não consegue abrir o pedido de outra.

O histórico continua disponível mesmo quando um ponto deixa de receber novos pedidos. Solicitações antigas, criadas antes de existirem ponto e identificação dos itens, aparecem sem esses dados, sem valores inventados. Os resultados do teste dessa compatibilidade estão em testes.md.

## 4 Executar coleta e consultar documentos

Uma coletora apta acessa Oportunidades, aceita a solicitação e agenda uma data futura (horário de São Paulo). Só a coletora que aceitou pode registrar a operação. Em Minhas coletas, ela informa o peso real, uma foto JPG ou PNG opcional, a destinação e, quando houver mídias declaradas, os dados de destruição de cada uma.

A solicitação só pode ser concluída depois de registradas a coleta, a destinação e todas as mídias previstas; caso contrário, a conclusão é recusada. Ao concluir, o sistema emite o CDF e o laudo, e o certificado de destruição apenas quando há mídias. Esses documentos são simulados e não têm validade legal. A geradora só consegue baixar os próprios documentos. A verificação pública confere a integridade do documento pelo hash, sem dar acesso aos PDFs.

## 5 Demonstração de sucesso e rejeição

- Fluxo de sucesso: cadastro fictício, consulta de pontos por categoria, identificação dos materiais, solicitação, histórico, edição enquanto ABERTA, aceite e agendamento, execução e destinação, conclusão e documentos.
- Rejeição: escolher uma categoria que o ponto não aceita e enviar, mostrando a mensagem de erro e que nenhum pedido foi gravado. Outra opção é tentar editar a solicitação depois do aceite e mostrar a recusa.
- Compartilhamento local: abrir duas instâncias com o perfil team no mesmo computador, criar uma solicitação na instância A e consultá-la ou baixar o documento na instância B. Esse ensaio usa um único computador; o teste entre dois computadores ainda não foi feito.

As evidências estão na pasta [evidencias](evidencias/). O teste de ponta a ponta do fechamento passou em 12 de 12 verificações (`evidencias/fechamento-20261124/resultado.json`), e os demais resultados estão em testes.md. As imagens de rodadas anteriores foram mantidas com suas datas originais.

## 6 Limites e cuidados

A homologação tem telas de envio, análise, aprovação e reprovação, mas ainda não existe a ação de suspender uma coletora. As telas de financeiro e de notificações não foram concluídas. Não use dados pessoais reais, fotos reais nem exponha credenciais. Problemas de acesso ao banco ou à rede são resolvidos pelo operador, sem apagar dados. As diferenças de datas e de tamanho do grupo no enunciado e as confirmações dos professores estão em [requisitos](requisitos.md) e [equipe](equipe.md).

O banco comum será transferido para uma VPS administrada por Felipe. A restauração do backup no computador dele já funcionou, mas a VPS, a rede e a cópia externa ainda não estão prontas. Enquanto isso, todos os clientes devem continuar apontando para o mesmo banco.

## Homologação e alertas retroativos

Em `/coletora/homologacao`, envie a Licença ambiental e o Cadastro IBAMA fictícios (PDF, JPG ou PNG, até 10 MB), informe a validade quando houver e clique em Enviar para análise. O ADMIN acessa `/admin/homologacoes`, consulta os arquivos e aprova ou reprova, informando o motivo. Se for reprovada, a coletora pode corrigir e reenviar. A aprovação exige que os documentos obrigatórios estejam válidos, e só então a coletora fica apta.

A aprovação publica o evento `ColetoraHomologadaEvent`, e o `AlertaAoHomologar` procura solicitações ABERTAS dentro do raio de atendimento, criando os alertas que faltam. Solicitações fora do raio ou já aceitas não geram alerta. A coletora só consegue baixar os arquivos da própria homologação. A tela mostra a situação SUSPENSA quando ela existe, mas não oferece a ação de suspender.
