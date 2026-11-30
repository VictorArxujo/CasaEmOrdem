# Roteiro do vídeo — CasaEmOrdem

Entrega final. **Máximo de 5 minutos.** O texto em citação é para falar; a lista
abaixo de cada bloco é o que fazer na tela. A narração soma cerca de 4 minutos,
deixando folga para as pausas da demonstração.

## Antes de gravar

- Instale o **APK de apresentação** (`CasaEmOrdem-1.0-demo.apk`). Ele é o mesmo
  aplicativo, mas a carga inicial já vem com todos os cenários montados: duas
  tarefas atrasadas, uma que vence hoje, uma nunca realizada, uma já concluída
  hoje, uma com sete conclusões no histórico, uma que ainda não venceu (e por
  isso não aparece no painel) e um ambiente vazio.
- Para refazer uma tomada, basta zerar os dados — a carga volta igual:
  `adb shell pm clear br.com.casaemordem`.
- Grave em retrato, com o microfone ligado. Comece com a tela inicial do
  Android aberta, o app ainda fechado.
- Fale devagar. Se faltar tempo, corte o bloco 6, não o 7.

### O que está carregado

| Tarefa | Ambiente | Frequência | Como aparece |
|---|---|---|---|
| Limpar a geladeira | Cozinha | Mensal | Atrasada 15 dias — topo do painel |
| Lavar o banheiro | Banheiro | Semanal | Atrasada 3 dias — topo do painel |
| Organizar o armário | Quarto | Pontual | Nunca realizada |
| Regar as plantas | Área externa | Diária | Feita ontem, pendente hoje; 7 conclusões no histórico |
| Trocar a roupa de cama | Quarto | Semanal | Vence exatamente hoje |
| Lavar a louça | Cozinha | Diária | Concluída hoje — riscada, no fim da lista |
| Aspirar a sala | Sala | Quinzenal | Feita há 3 dias: **não** aparece no painel |

A Lavanderia é um ambiente sem tarefas, para demonstrar a exclusão de ambiente.

---

## 1 · Apresentação — 0:00 a 0:25

> Oi, eu sou o Victor dos Santos Araujo, RA 2475553, do curso de Engenharia da
> Computação. Esse é o meu projeto da disciplina de Desenvolvimento para
> Dispositivos Móveis: um aplicativo Android chamado CasaEmOrdem.

**Tela:** a inicial do Android, com o ícone do app à vista.

## 2 · Tema e objetivo — 0:25 a 0:55

> O tema é organização de tarefas domésticas. O problema é que tarefa de casa
> não tem hora marcada, e cada uma se repete num ritmo diferente: a louça é
> todo dia, o banheiro é toda semana, a geladeira é uma vez por mês. Aí é fácil
> perder a conta e deixar acumular.
>
> O objetivo do aplicativo é responder uma pergunta só, todo dia: o que precisa
> ser feito hoje. E deixar marcar que já foi feito com um toque. Ele funciona
> inteiro offline, sem login, sem internet e sem pedir nenhuma permissão —
> os dados ficam em um banco SQLite dentro do próprio aparelho.

**Tela:** abra o aplicativo enquanto fala a segunda parte.

## 3 · Painel do dia — 0:55 a 1:40

> Essa é a tela inicial, o painel de hoje. Ele lista só o que está pendente,
> com as tarefas atrasadas no topo, e mostra o progresso do dia aqui em cima.

*(marque uma tarefa)*

> Quando eu marco como concluída, o aplicativo grava a data de hoje, a tarefa
> sai da lista de pendentes e o contador atualiza na hora.

*(desmarque a mesma tarefa)*

> E se eu marquei por engano, desmarcar no mesmo dia desfaz o registro.

**Tela:** 1. mostre a lista e o contador · 2. marque uma tarefa · 3. desmarque.

## 4 · Cadastro, validação e histórico — 1:40 a 2:40

> Para criar uma tarefa, uso esse botão. Ela tem nome, o ambiente da casa a que
> pertence e a frequência de repetição.

*(toque em Salvar com o nome vazio)*

> Os formulários são validados antes de gravar qualquer coisa no banco. Vazio
> ele não aceita.

*(digite um nome que já existe no mesmo ambiente, ex.: "Lavar a louça" na Cozinha)*

> Nome repetido dentro do mesmo ambiente também não, para não duplicar tarefa.

*(corrija o nome, escolha ambiente e frequência, salve)*

> Salvando, ela já aparece na lista.

*(abra a tarefa de novo)*

> Tocando na tarefa eu abro a edição. Aqui dá para alterar, excluir com
> confirmação, e ver o histórico: todas as vezes que ela foi concluída.

**Tela:** 1. botão *Nova tarefa* · 2. salvar vazio · 3. nome repetido ·
4. preencher e salvar · 5. abrir a tarefa e mostrar o histórico.

## 5 · Ambientes — 2:40 a 3:35

> A segunda tela é a de ambientes, os cômodos da casa. Cada um mostra quantas
> tarefas tem e quantas estão pendentes.

*(entre em um ambiente)*

> Entrando no cômodo, vejo todas as tarefas dele, inclusive as que ainda não
> venceram e por isso não estão no painel de hoje.

*(volte, crie um ambiente novo)*

> Os ambientes também são um cadastro completo: dá para criar,

*(renomeie um ambiente que tenha tarefas)*

> renomear — e, quando eu renomeio, o nome muda junto nas tarefas daquele
> cômodo —

*(tente excluir um ambiente com tarefas)*

> e excluir. Mas excluir só é liberado se o ambiente estiver vazio, para não
> deixar tarefa órfã.

**Tela:** 1. aba *Ambientes* pela barra inferior · 2. entrar em um cômodo ·
3. criar · 4. renomear · 5. tentar excluir um com tarefas.

## 6 · Recorrência — 3:35 a 4:05

> O que faz a tarefa voltar sozinha é a frequência. São cinco: pontual, que não
> se repete, diária, semanal, quinzenal e mensal. O aplicativo guarda a data da
> última execução e compara em dias inteiros, não em horas — então concluir
> quase meia-noite e abrir o app depois da meia-noite não conta como um dia.
> Passou o intervalo, a tarefa volta para o painel; passou do prazo, ela
> aparece como atrasada, destacada e no topo. Essas duas aqui em cima estão
> atrasadas: a geladeira é mensal e faz quarenta e cinco dias, o banheiro é
> semanal e faz dez.
>
> E a mão contrária também vale: tem uma tarefa de aspirar a sala, quinzenal,
> que foi feita há três dias. Ela existe, mas não está no painel de hoje,
> porque ainda não venceu — ela aparece se eu entrar no ambiente Sala.

**Tela:** volte ao painel e aponte as duas atrasadas no topo; se der tempo,
entre em *Ambientes → Sala* para mostrar a tarefa que não está no painel.

## 7 · Considerações finais — 4:05 a 5:00

> Resumindo o que foi entregue: sete funcionalidades, banco local com três
> tabelas — ambiente, tarefa e execução —, quatro telas integradas, interface
> em Material Design 3 e dez testes unitários sobre a regra de recorrência, que
> é a parte onde um erro passaria despercebido na tela.
>
> O que ficou de fora, e foi escolha minha para manter o escopo: notificações,
> porque é preciso abrir o app para ver o painel; backup ou sincronização, os
> dados vivem só no aparelho; e intervalo personalizado, tipo "a cada dez
> dias" — as cinco frequências cobrem os casos comuns.
>
> O código está no GitHub, em github.com/VictorArxujo/CasaEmOrdem. Obrigado.

**Tela:** pode ficar no painel do app ou mostrar o repositório.
