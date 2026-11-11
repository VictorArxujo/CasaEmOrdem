package br.com.casaemordem.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/** Criação e versionamento do banco local do aplicativo. */
public class DatabaseHelper extends SQLiteOpenHelper {
    public static final String NOME_BANCO = "casaemordem.db";
    public static final int VERSAO = 2;

    // Tabela de tarefas
    public static final String TABELA_TAREFA = "tarefa";
    public static final String COL_ID = "id";
    public static final String COL_NOME = "nome";
    public static final String COL_AMBIENTE = "ambiente";
    public static final String COL_FREQUENCIA = "frequencia";
    public static final String COL_ULTIMA_EXECUCAO = "ultima_execucao";
    public static final String COL_CRIADA_EM = "criada_em";

    // Tabela de ambientes, agora administrados pelo próprio usuário
    public static final String TABELA_AMBIENTE = "ambiente";
    public static final String COL_AMBIENTE_NOME = "nome";
    public static final String COL_AMBIENTE_CRIADO_EM = "criado_em";

    // Histórico de execuções, uma linha por check-in
    public static final String TABELA_EXECUCAO = "execucao";
    public static final String COL_EXEC_TAREFA_ID = "tarefa_id";
    public static final String COL_EXEC_DATA = "data";

    private static final String CRIAR_AMBIENTE =
            "CREATE TABLE " + TABELA_AMBIENTE + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_AMBIENTE_NOME + " TEXT NOT NULL UNIQUE, "
                    + COL_AMBIENTE_CRIADO_EM + " INTEGER NOT NULL)";

    private static final String CRIAR_TAREFA =
            "CREATE TABLE " + TABELA_TAREFA + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_NOME + " TEXT NOT NULL, "
                    + COL_AMBIENTE + " TEXT NOT NULL, "
                    + COL_FREQUENCIA + " TEXT NOT NULL, "
                    + COL_ULTIMA_EXECUCAO + " INTEGER NOT NULL DEFAULT 0, "
                    + COL_CRIADA_EM + " INTEGER NOT NULL)";

    private static final String CRIAR_EXECUCAO =
            "CREATE TABLE " + TABELA_EXECUCAO + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_EXEC_TAREFA_ID + " INTEGER NOT NULL, "
                    + COL_EXEC_DATA + " INTEGER NOT NULL)";

    private static final String[] AMBIENTES_PADRAO =
            {"Cozinha", "Banheiro", "Quarto", "Sala", "Área externa"};

    public DatabaseHelper(Context context) {
        super(context, NOME_BANCO, null, VERSAO);
    }

    @Override
    public void onCreate(SQLiteDatabase banco) {
        banco.execSQL(CRIAR_AMBIENTE);
        banco.execSQL(CRIAR_TAREFA);
        banco.execSQL(CRIAR_EXECUCAO);
        banco.execSQL("CREATE INDEX idx_execucao_tarefa ON " + TABELA_EXECUCAO
                + " (" + COL_EXEC_TAREFA_ID + ")");
        inserirDadosIniciais(banco);
    }

    @Override
    public void onUpgrade(SQLiteDatabase banco, int versaoAntiga, int versaoNova) {
        banco.execSQL("DROP TABLE IF EXISTS " + TABELA_EXECUCAO);
        banco.execSQL("DROP TABLE IF EXISTS " + TABELA_TAREFA);
        banco.execSQL("DROP TABLE IF EXISTS " + TABELA_AMBIENTE);
        onCreate(banco);
    }

    /** Carga inicial para que o aplicativo não abra vazio na primeira execução. */
    private void inserirDadosIniciais(SQLiteDatabase banco) {
        long agora = System.currentTimeMillis();
        for (String ambiente : AMBIENTES_PADRAO) {
            banco.execSQL("INSERT INTO " + TABELA_AMBIENTE + " (" + COL_AMBIENTE_NOME + ", "
                    + COL_AMBIENTE_CRIADO_EM + ") VALUES (?, ?)", new Object[]{ambiente, agora});
        }
        inserirTarefa(banco, "Lavar a louça", "Cozinha", "DIARIA", agora);
        inserirTarefa(banco, "Trocar a roupa de cama", "Quarto", "SEMANAL", agora);
        inserirTarefa(banco, "Lavar o banheiro", "Banheiro", "SEMANAL", agora);
        inserirTarefa(banco, "Limpar a geladeira", "Cozinha", "MENSAL", agora);
        inserirTarefa(banco, "Regar as plantas", "Área externa", "DIARIA", agora);
    }

    private void inserirTarefa(SQLiteDatabase banco, String nome, String ambiente,
                               String frequencia, long agora) {
        banco.execSQL("INSERT INTO " + TABELA_TAREFA + " (" + COL_NOME + ", " + COL_AMBIENTE + ", "
                        + COL_FREQUENCIA + ", " + COL_ULTIMA_EXECUCAO + ", " + COL_CRIADA_EM
                        + ") VALUES (?, ?, ?, 0, ?)",
                new Object[]{nome, ambiente, frequencia, agora});
    }
}
