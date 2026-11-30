package br.com.casaemordem.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.Calendar;

import br.com.casaemordem.BuildConfig;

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
        if (BuildConfig.DADOS_DEMO) {
            inserirDadosDemonstracao(banco);
        } else {
            inserirDadosIniciais(banco);
        }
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

    // ----------------------------------------------------------- demonstracao

    private static final String[] AMBIENTES_DEMO =
            {"Cozinha", "Banheiro", "Quarto", "Sala", "Área externa", "Lavanderia"};

    /**
     * Carga usada apenas no build de apresentação. Monta de uma vez todos os
     * estados que o aplicativo sabe representar: tarefa atrasada, tarefa que vence
     * hoje, tarefa nunca realizada, tarefa já concluída hoje, tarefa com
     * histórico longo, tarefa que ainda não venceu (e por isso fica fora do
     * painel do dia) e um ambiente vazio.
     */
    private void inserirDadosDemonstracao(SQLiteDatabase banco) {
        long agora = System.currentTimeMillis();
        for (String ambiente : AMBIENTES_DEMO) {
            banco.execSQL("INSERT INTO " + TABELA_AMBIENTE + " (" + COL_AMBIENTE_NOME + ", "
                    + COL_AMBIENTE_CRIADO_EM + ") VALUES (?, ?)", new Object[]{ambiente, agora});
        }
        // atrasada há 15 dias
        inserirComHistorico(banco, "Limpar a geladeira", "Cozinha", "MENSAL",
                new int[]{45, 80}, agora);
        // atrasada há 3 dias
        inserirComHistorico(banco, "Lavar o banheiro", "Banheiro", "SEMANAL",
                new int[]{10, 17, 24}, agora);
        // vence exatamente hoje: pendente, mas ainda não atrasada
        inserirComHistorico(banco, "Trocar a roupa de cama", "Quarto", "SEMANAL",
                new int[]{7, 14, 21, 28}, agora);
        // histórico longo, feita ontem e pendente de novo hoje
        inserirComHistorico(banco, "Regar as plantas", "Área externa", "DIARIA",
                new int[]{1, 2, 3, 4, 5, 6, 7}, agora);
        // nunca realizada
        inserirComHistorico(banco, "Organizar o armário", "Quarto", "PONTUAL",
                new int[]{}, agora);
        // já concluída hoje: aparece riscada no fim da lista
        inserirComHistorico(banco, "Lavar a louça", "Cozinha", "DIARIA",
                new int[]{0, 1, 2, 3}, agora);
        // feita há 3 dias e só vence daqui a 12: fica fora do painel do dia
        inserirComHistorico(banco, "Aspirar a sala", "Sala", "QUINZENAL",
                new int[]{3}, agora);
    }

    /** Insere a tarefa e as execuções informadas, em dias atrás a partir de hoje. */
    private void inserirComHistorico(SQLiteDatabase banco, String nome, String ambiente,
                                     String frequencia, int[] diasAtras, long agora) {
        long ultima = 0L;
        long[] datas = new long[diasAtras.length];
        for (int i = 0; i < diasAtras.length; i++) {
            datas[i] = inicioDoDiaAtras(diasAtras[i]);
            if (datas[i] > ultima) ultima = datas[i];
        }

        ContentValues tarefa = new ContentValues();
        tarefa.put(COL_NOME, nome);
        tarefa.put(COL_AMBIENTE, ambiente);
        tarefa.put(COL_FREQUENCIA, frequencia);
        tarefa.put(COL_ULTIMA_EXECUCAO, ultima);
        tarefa.put(COL_CRIADA_EM, agora);
        long id = banco.insert(TABELA_TAREFA, null, tarefa);

        for (long data : datas) {
            ContentValues execucao = new ContentValues();
            execucao.put(COL_EXEC_TAREFA_ID, id);
            execucao.put(COL_EXEC_DATA, data);
            banco.insert(TABELA_EXECUCAO, null, execucao);
        }
    }

    /**
     * Início do dia de N dias atrás. É o mesmo formato que o aplicativo grava
     * ao registrar um check-in, para que desfazer e recalcular funcionem igual.
     */
    private static long inicioDoDiaAtras(int dias) {
        Calendar calendario = Calendar.getInstance();
        calendario.add(Calendar.DAY_OF_YEAR, -dias);
        calendario.set(Calendar.HOUR_OF_DAY, 0);
        calendario.set(Calendar.MINUTE, 0);
        calendario.set(Calendar.SECOND, 0);
        calendario.set(Calendar.MILLISECOND, 0);
        return calendario.getTimeInMillis();
    }
}
