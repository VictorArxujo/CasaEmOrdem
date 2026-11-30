# Roteiro do vídeo de apresentação — CasaEmOrdem

Vídeo da entrega final. **Máximo de 5 minutos.** O tempo abaixo já está apertado
de propósito: se cada bloco estourar 10 segundos, o vídeo passa do limite.

## Antes de gravar

- Instale o aplicativo no aparelho ou no emulador e **apague os dados** antes
  (Configurações → Apps → CasaEmOrdem → Limpar armazenamento), para que ele
  abra com os cinco ambientes e as cinco tarefas de exemplo.
- Marque uma tarefa semanal como concluída e, se der, mude a data do aparelho
  para oito dias à frente: assim existe uma tarefa **atrasada** em destaque
  para mostrar. Se não quiser mexer no relógio, pule a demonstração do atraso
  e apenas explique a regra.
- Grave a tela do aparelho com áudio, em pé (retrato). Deixe o aplicativo já
  instalado e a tela inicial do Android aberta ao começar.
- Fale devagar. É melhor mostrar menos coisas com calma do que correr por tudo.

## Blocos

### 0:00 – 0:30 — Apresentação

Diga nome, RA e disciplina. Apresente o aplicativo:

> O CasaEmOrdem é um aplicativo Android para organizar tarefas domésticas.
> O problema que ele resolve é que tarefa de casa não tem hora marcada: cada
> uma se repete em um ritmo diferente, então ela passa despercebida até virar
> acúmulo. O aplicativo responde uma pergunta só — o que precisa ser feito
> hoje — e deixa registrar a conclusão em um toque.

### 0:30 – 1:00 — Funcionalidades, em resumo

Sem mostrar a tela ainda, ou já abrindo o aplicativo: painel do dia, check-in
de conclusão, cadastro de tarefas e de ambientes, cinco frequências de
repetição e histórico de execuções. Tudo offline, sem login, sem internet e
sem nenhuma permissão do sistema; os dados ficam em um SQLite no aparelho.

### 1:00 – 1:45 — Painel do dia

1. Abra o aplicativo pelo ícone.
2. Mostre a lista do dia, com as atrasadas no topo, e o contador de progresso.
3. Marque uma tarefa como concluída — o progresso muda na hora.
4. Desmarque a mesma tarefa para mostrar que dá para desfazer no mesmo dia.

### 1:45 – 2:45 — Cadastro, validação e edição

1. Toque no botão flutuante de nova tarefa.
2. Tente salvar com o nome vazio → mostre o erro no campo.
3. Digite um nome que já existe no mesmo ambiente → mostre o aviso de repetido.
4. Preencha nome, ambiente e frequência e salve. A tarefa aparece na lista.
5. Toque nela de novo para abrir a edição: mostre o histórico de execuções e o
   botão de excluir, com a confirmação.

### 2:45 – 3:45 — Ambientes

1. Vá para a aba **Ambientes** pela barra inferior.
2. Mostre os cômodos com o total de tarefas e quantas estão pendentes.
3. Entre em um ambiente e mostre as tarefas dele.
4. Crie um ambiente novo.
5. Renomeie um ambiente existente e mostre que o nome mudou também nas tarefas.
6. Tente excluir um ambiente que tem tarefas → mostre o bloqueio.

### 3:45 – 4:15 — Recorrência

Explique, com a tela do painel à vista:

> Cada tarefa tem uma frequência: pontual, diária, semanal, quinzenal ou
> mensal. O aplicativo guarda a data da última execução e compara em dias
> inteiros, não em horas. Quando passa o intervalo, a tarefa volta sozinha
> para o painel; se passou do prazo, ela aparece como atrasada, no topo.

### 4:15 – 5:00 — Considerações finais

O que foi entregue: sete funcionalidades, banco local com três tabelas
(ambiente, tarefa e execução), quatro telas integradas, interface em Material
Design 3 e dez testes unitários sobre a regra de recorrência.

O que ficou de fora, e por quê: notificações, backup e sincronização, e
intervalo de repetição personalizado — todos fora do escopo para manter o
aplicativo simples dentro do prazo das entregas.

Encerre com o endereço do repositório: github.com/VictorArxujo/CasaEmOrdem
