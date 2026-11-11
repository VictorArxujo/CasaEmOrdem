# CasaEmOrdem

Aplicativo Android nativo em Java para organizar tarefas domésticas pessoais,
com armazenamento local e funcionamento offline.

Projeto da disciplina de Desenvolvimento para Dispositivos Móveis —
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

## Testes

As regras de recorrência e o cálculo de datas têm testes unitários:

```bash
./gradlew testDebugUnitTest
```

## Próximas etapas

- Notificações com os lembretes das tarefas do dia.
- Vídeo de apresentação e execução para a entrega final.
