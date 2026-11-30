# CasaEmOrdem

Aplicativo Android nativo em Java para organizar tarefas domésticas pessoais,
com armazenamento local e funcionamento offline.

Versão 1.0 — projeto da disciplina de Desenvolvimento para Dispositivos Móveis —
UTFPR, Campus Cornélio Procópio — Victor dos Santos Araujo (RA 2475553).

## Funcionalidades

- **Painel do dia** com as tarefas pendentes e atrasadas, atrasadas no topo e
  progresso do dia.
- **Check-in** que grava a data da conclusão e pode ser desfeito no mesmo dia.
- **CRUD de tarefas**: cadastrar, listar, editar e excluir, com confirmação.
- **CRUD de ambientes**: criar, renomear e excluir os cômodos da casa. Renomear
  propaga o novo nome para as tarefas; excluir é bloqueado se houver tarefas.
- **Frequência e recorrência**: pontual, diária, semanal, quinzenal e mensal.
- **Histórico de execuções** por tarefa, exibido na tela de edição.
- **Validações** de nome obrigatório, tamanho mínimo e máximo, presença de
  letras e duplicidade dentro do mesmo ambiente.

## Tecnologias

Android nativo em Java 17, AndroidX AppCompat, Material 3, RecyclerView e
SQLite via `SQLiteOpenHelper`. Min SDK 23, target e compile SDK 35.

## Estrutura do código

```
br.com.casaemordem
├── MainActivity           painel do dia e check-in
├── RoomsActivity          ambientes da casa e seu cadastro
├── RoomTasksActivity      tarefas de um ambiente
├── NewTaskActivity        cadastro, edição e histórico de tarefa
├── data/                  DatabaseHelper, TarefaDao e AmbienteDao
├── model/                 Tarefa e Frequencia, com as regras de recorrência
├── ui/                    adaptadores de RecyclerView e barra de navegação
└── util/                  datas e regras de validação
```

## Como executar

```bash
git clone https://github.com/VictorArxujo/CasaEmOrdem.git
cd CasaEmOrdem
./gradlew assembleDebug
```

Ou abra a pasta no Android Studio e aguarde a sincronização do Gradle. É
necessário ter o SDK Android 35 instalado. O ponto de entrada é `MainActivity`.

### Build de apresentação

Existe um `buildType` chamado `demo`, usado só para gravar o vídeo da entrega.
É o mesmo código do aplicativo; o que muda é a carga inicial do banco, que já
vem com todos os cenários montados — tarefas atrasadas, uma concluída hoje,
uma nunca realizada, uma com histórico longo, uma que ainda não venceu e um
ambiente vazio.

```bash
./gradlew assembleDemo
```

O build normal (`debug` e `release`) continua abrindo com a carga simples de
cinco ambientes e cinco tarefas de exemplo.

## Testes

As regras de recorrência e o cálculo de datas têm testes unitários — dez casos,
que cobrem os limites exatos de cada frequência, a tarefa pontual, a tarefa
nunca executada e a independência em relação ao horário do dia:

```bash
./gradlew testDebugUnitTest
```

A verificação completa (compilação, testes e análise estática) é:

```bash
./gradlew clean assembleDebug testDebugUnitTest lintDebug
```

Resultado da última execução sobre o código desta versão: build bem-sucedido,
10 testes e 0 falhas, lint com 0 erros e 8 avisos.

## Limitações conhecidas

- Sem notificações: é preciso abrir o aplicativo para ver o painel do dia.
- Sem sincronização ou backup; os dados vivem apenas no aparelho.
- Um usuário por aparelho, sem contas nem divisão de tarefas.
- As cinco frequências são fixas, sem intervalo personalizado.
- Mudança de esquema recria as tabelas em vez de migrar os dados.

## Documentação

Os documentos de cada entrega estão na raiz do repositório, em PDF. A
documentação completa do projeto está em *Entrega Final — CasaEmOrdem*, e o
roteiro do vídeo de apresentação está em [ROTEIRO-VIDEO.md](ROTEIRO-VIDEO.md).
