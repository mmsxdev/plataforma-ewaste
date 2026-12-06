# Relatório técnico — Lógica e Teoria dos Números

## 1 Introdução

O aplicativo E-Waste registra materiais eletrônicos e acompanha o descarte desses materiais. Neste relatório, relacionamos requisitos concretos do sistema à lógica matemática e apresentamos um exemplo didático de criptografia. Os requisitos acadêmicos seguem o documento oficial do Projeto Integrador (Faculdade SENAI FATESG, 2026, p. 4-5). A relação entre cada requisito, o código que o implementa e os testes correspondentes está no documento de rastreabilidade do projeto (rastreabilidade.md).

## 2 Parte I — Lógica aplicada a requisitos

Trabalhamos com o seguinte domínio: usuários u, solicitações s, pontos p e documentos d. O predicado Auth(u) indica que o usuário tem uma sessão válida. Dona(u,s) indica que a empresa do usuário é a geradora da solicitação, e Vencedora(u,s) indica que a empresa do usuário é a coletora que aceitou s. Aberta(s) indica que a solicitação está com status ABERTA. Os conectivos seguem a lógica proposicional e de predicados apresentada por Rosen (2019). As fórmulas descrevem quando uma operação é permitida; quem impede de fato uma chamada indevida é o código que verifica essas condições.

| Regra / requisito | Formalização | Interpretação e código relacionado |
| --- | --- | --- |
| RN01 / RF01 | Cadastrar(u) ⇒ EmailLivre(u) ∧ CnpjLivre(u) ∧ DadosValidos(u) | Implementada no CadastroService e nas restrições de unicidade do banco. A verificação feita antes de gravar não resolve o caso de dois cadastros simultâneos, por isso quem decide a unicidade é o banco. |
| RN02 / RF06 | VerHistorico(u,s) ⇒ Auth(u) ∧ (Dona(u,s) ∨ Vencedora(u,s)) | O SolicitacaoController mostra a linha do tempo para a geradora dona, e o ColetaController mostra para a coletora vencedora. Outra empresa do mesmo perfil recebe 404, e um usuário de perfil errado recebe 403. |
| RN03 / RF05 | CriarComPonto(s,p) ⇒ Ativo(p) ∧ Aceita(p,Categoria(s)) | O ponto selecionado precisa estar ativo e aceitar a categoria da solicitação. Solicitações antigas sem ponto continuam aceitas por compatibilidade e não passam por essa verificação. |
| RN05 / RF07 | Editar(u,s) ⇔ Auth(u) ∧ PerfilGeradora(u) ∧ Dona(u,s) ∧ Aberta(s) | A edição se limita à descrição e à identificação. O bloqueio do registro e uma nova verificação do status impedem que uma mudança de estado concorrente passe despercebida. |
| RN06 / RF10 | Concluir(s) ⇒ Coletada(s) ∧ Destinada(s) ∧ (TemMidias(s) ⇒ TodasRegistradas(s)) | Implementada em RastreioService.concluir e verificada pelo teste regraR3ExigeColetaDestinacaoETodasAsMidias. Quando não há mídias, a implicação interna é verdadeira, mas a coleta e a destinação continuam obrigatórias. |
| RN07 / RF08 | Baixar(u,d) ⇒ Auth(u) ∧ GeradoraDona(u,d) | Implementada no DocumentoService e em uma rota restrita. Saber o ID de um documento não dá permissão para baixá-lo. |

### 2.1 Tabela-verdade de edição

Considerando que a sessão e o perfil já são válidos, chamamos D = Dona(u,s), A = Aberta(s) e P = D ∧ A:

| D | A | P |
| --- | --- | --- |
| F | F | F |
| F | V | F |
| V | F | F |
| V | V | V |

Só o último caso permite a edição. Se a sessão ou o perfil não forem válidos, a condição completa fica falsa mesmo com D e A verdadeiros.

### 2.2 Tabela-verdade de mídias para conclusão

Considerando que a coleta e a destinação já foram registradas, chamamos M = TemMidias(s), T = TodasRegistradas(s) e P = ¬M ∨ T, que é equivalente a M ⇒ T:

| M | T | ¬M ∨ T |
| --- | --- | --- |
| F | F | V |
| F | V | V |
| V | F | F |
| V | V | V |

No aplicativo, T significa que a quantidade de mídias declarada é igual à quantidade registrada. Se nenhuma mídia foi declarada, não há nada a registrar e a fórmula é verdadeira por vacuidade. As linhas com M falso mostram esse comportamento da implicação e não representam um caso de uso diferente. Como a tabela parte do pressuposto de que coleta e destinação já existem, o teste real também verifica essas duas condições.

### 2.3 Tabela-verdade de consulta ao histórico

Chamamos A = Auth(u), D = Dona(u,s), C = Vencedora(u,s) e P = A ∧ (D ∨ C):

| A | D | C | P |
| --- | --- | --- | --- |
| F | F | F | F |
| F | F | V | F |
| F | V | F | F |
| F | V | V | F |
| V | F | F | F |
| V | F | V | V |
| V | V | F | V |
| V | V | V | V |

Sem sessão, nenhuma combinação permite a consulta. Com sessão, basta ser a geradora dona ou a coletora vencedora, já que a disjunção é inclusiva. As linhas em que D e C são verdadeiros ao mesmo tempo não acontecem no aplicativo, porque uma empresa é GERADORA ou COLETORA (há um CHECK em `empresa.tipo`). Mantivemos essas linhas apenas para completar a tabela lógica.

### 2.4 Ambiguidades e consistência

Ao analisar os requisitos selecionados, encontramos os seguintes pontos:

a) ambiguidade: o enunciado fala em “usuário” sem dizer se é uma pessoa física ou o representante de uma empresa. Mantivemos o modelo B2B, que foi aceito pelos professores;

b) ambiguidade: a expressão “entrega ou coleta” não deixa claro se os dois modos são obrigatórios;

c) ambiguidade: “atualização de dados” não diz em quais estados os campos podem ser alterados. A RN05 define esse limite: só a descrição e a identificação podem ser editadas, e apenas enquanto a solicitação está ABERTA;

d) ambiguidade: escolher um ponto de coleta não significa escolher a coletora vencedora. Por isso, o roteamento B2B das solicitações é tratado separadamente do local informado;

e) contradição aparente: lida sozinha, a funcionalidade 7 do enunciado (consulta, atualização e organização dos dados) permitiria gerenciar qualquer registro, o que entra em conflito com a funcionalidade 8 (controle de acesso e proteção). As regras RN02, RN05 e RN07 restringem cada operação à empresa dona ou à vencedora, e assim as duas exigências podem valer ao mesmo tempo;

f) inconsistência potencial: se uma solicitação CONCLUIDA pudesse voltar a um estado anterior, o histórico e os documentos já emitidos ficariam comprometidos. A RN04 só permite avançar, e a classe `TransicoesSolicitacao` recusa regressões;

g) inconsistência encontrada durante a revisão: a primeira versão da fórmula de VerHistorico considerava apenas a geradora dona, mas a coletora vencedora também consulta a linha do tempo da coleta. Como a fórmula é uma condição necessária, o código estava em desacordo com ela. Corrigimos a RN02 para usar Dona ∨ Vencedora, como mostra a tabela-verdade de consulta ao histórico.

Também encontramos inconsistências de datas e de grupos no PDF do enunciado. Elas estão descritas no documento de requisitos (requisitos.md), junto com as interpretações e datas que a equipe adotou.

As regras revisadas podem ser satisfeitas ao mesmo tempo. Por exemplo, a geradora dona edita a solicitação enquanto ela está ABERTA (D e A verdadeiros na tabela-verdade de edição) e, depois da conclusão, ela e a coletora vencedora consultam o histórico. Não encontramos contradição formal entre as seis fórmulas.

## 3 Parte II — Teoria dos Números e criptografia

O aplicativo guarda dados que precisam de proteção de acordo com a finalidade e com quem pode acessá-los: nome e e-mail do responsável, telefone, endereço, senha, localização, documentos e evidências (Stallings, 2017). A senha é protegida por **hash BCrypt**, que não pode ser descriptografado. Os documentos usam SHA-256 para verificar a integridade, o que não cifra o conteúdo. O uso de HTTPS e SMB e a proteção dos servidores dependem do ambiente onde o sistema é instalado. O exemplo a seguir é apenas didático: ele não faz parte da autenticação e não deve ser usado para proteger dados reais.

### 3.1 Conceitos

Dizemos que a divide b quando existe um inteiro k tal que b = ak. Um número primo tem exatamente dois divisores positivos: 1 e ele mesmo. O MDC permite saber se dois números são coprimos, condição necessária para calcular o inverso modular usado no exemplo. A congruência a ≡ b (mod n) significa que n divide a−b, e a aritmética modular trabalha com as classes de restos da divisão por n. A dificuldade de fatorar produtos de primos grandes é uma das bases do RSA (Rivest; Shamir; Adleman, 1978). Os números do nosso exemplo são pequenos de propósito, para que as contas possam ser feitas à mão, e por isso não oferecem segurança. Os conceitos seguem Rosen (2019).

| Conceito | Onde aparece no exemplo |
| --- | --- |
| Números primos | p = 5 e q = 11 formam n = 55 |
| Divisibilidade e MDC | e = 3 só serve porque MDC(3, 40) = 1, calculado pelo algoritmo de Euclides |
| Congruência | d é o inverso de e: 3·27 ≡ 1 (mod 40) |
| Aritmética modular | cifrar e decifrar são potências reduzidas módulo 55 |

### 3.2 Exemplo RSA calculável à mão

Escolhemos os primos distintos p=5 e q=11, o que dá n=pq=55 e φ(n)=(p−1)(q−1)=40. Em seguida, escolhemos e=3. Pelo algoritmo de Euclides, 40=13·3+1 e 3=3·1+0. O último resto não nulo é 1, portanto MDC(3,40)=1. Da identidade 1=40−13·3, o inverso de 3 módulo 40 é −13 ≡ 27. Assim, d=27 e ed=81=2·40+1 ≡1 (mod 40). A chave pública é (e,n)=(3,55) e a chave privada é (d,n)=(27,55). Em um uso real, p, q e φ(n) seriam mantidos em segredo, porque quem consegue fatorar n calcula φ(n) e, a partir dele, encontra d.

Usamos como mensagem o número fictício m=7, que satisfaz 0≤m<n e MDC(7,55)=1. A cifragem é c=m^e mod n: 7³=343=6·55+13, então **c=13**.

Para decifrar, calculamos 13²⁷ mod 55 por quadrados sucessivos: 13²=169 ≡4; 13⁴≡16; 13⁸≡256≡36; 13¹⁶≡1296≡31 (mod 55). Como 27=16+8+2+1, temos:

13²⁷ ≡31·36·4·13 ≡16·4·13 ≡9·13 ≡117 ≡ **7** (mod 55).

Conferindo os restos: 31·36=1116=20·55+16; 16·4=64=55+9; 9·13=117=2·55+7. Recuperamos, portanto, a mensagem m. Como ed=1+2φ(n) e m é coprimo a n, o teorema de Euler também justifica que m^ed ≡m. A demonstração geral do RSA vale também para mensagens que não são coprimas a n, mas aqui mostramos apenas este caso.

Também implementamos essas contas em Java, sem BigInteger e sem biblioteca de criptografia. A classe `RsaManual` (`src/main/java/br/com/ewaste/shared/cripto`) calcula o MDC pelo algoritmo de Euclides, o inverso pelo Euclides estendido e a potência modular por quadrados sucessivos, seguindo a mesma sequência 13², 13⁴, 13⁸ e 13¹⁶ usada acima. O teste `RsaManualTest.exemploDoRelatorioCifra7Em13EVoltaPara7` confere n = 55, d = 27, c = 13 e a volta para m = 7. Outro teste cifra um texto letra por letra e mostra um limite do método: a mesma letra sempre vira o mesmo número. O resultado da execução desses testes fica registrado no documento de testes (testes.md). Esses testes conferem as contas, e não a segurança do aplicativo. O exemplo também não tem padding, tamanho de chave seguro, gestão de chaves nem codificação de mensagens.

## 4 Conclusão

Formalizar as regras nos obrigou a deixar claras as condições de autorização e de estado de cada operação, e mostrou que uma condição isolada não basta para autorizar uma ação. Isso ficou evidente na própria revisão: ao comparar a fórmula da consulta ao histórico com o código, encontramos o caso da coletora vencedora, que a regra escrita não cobria. Na Parte II, o exemplo mostrou como primos, MDC e congruências participam da construção das chaves e da recuperação da mensagem. A proteção real do aplicativo depende do BCrypt, do controle de acesso e da configuração do ambiente, e não deste RSA didático.

## Referências

FACULDADE SENAI FATESG. **Projeto Integrador 2026-2: Engenharia de Software, 4º período**. Goiânia, 2026. 9 p. Documento fornecido à equipe, arquivo PI2026-2 ENG4-T1.pdf.

RIVEST, Ronald L.; SHAMIR, Adi; ADLEMAN, Leonard. A method for obtaining digital signatures and public-key cryptosystems. **Communications of the ACM**, [S. l.], v. 21, n. 2, p. 120-126, 1978. Disponível em: https://people.csail.mit.edu/rivest/Rsapaper.pdf. Acesso em: 23 nov. 2026.

ROSEN, Kenneth H. **Discrete mathematics and its applications**. 8. ed. New York: McGraw-Hill Education, 2019.

STALLINGS, William. **Cryptography and network security**: principles and practice. 7. ed. Boston: Pearson, 2017.
