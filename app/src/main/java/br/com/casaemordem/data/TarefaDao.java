package br.com.casaemordem.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import br.com.casaemordem.model.Frequencia;
import br.com.casaemordem.model.Tarefa;
import br.com.casaemordem.util.Datas;

/** Acesso às tarefas gravadas no banco local: CRUD, filtros do painel e check-in. */
public class TarefaDao {
    private final DatabaseHelper helper;

    public TarefaDao(Context context) {
        this.helper = new DatabaseHelper(context.getApplicationContext());
    }

    // ------------------------------------------------------------- CRUD

    public long inserir(Tarefa tarefa) {
        SQLiteDatabase banco = helper.getWritableDatabase();
        long id = banco.insert(DatabaseHelper.TABELA_TAREFA, null, paraContentValues(tarefa));
        tarefa.setId(id);
        return id;
    }

    public int atualizar(Tarefa tarefa) {
        SQLiteDatabase banco = helper.getWritableDatabase();
        return banco.update(DatabaseHelper.TABELA_TAREFA, paraContentValues(tarefa),
                DatabaseHelper.COL_ID + " = ?", new String[]{String.valueOf(tarefa.getId())});
    }

    /** Exclui a tarefa e, junto, o histórico de execuções que pertencia a ela. */
    public int excluir(long id) {
        SQLiteDatabase banco = helper.getWritableDatabase();
        banco.beginTransaction();
        try {
            banco.delete(DatabaseHelper.TABELA_EXECUCAO,
                    DatabaseHelper.COL_EXEC_TAREFA_ID + " = ?", new String[]{String.valueOf(id)});
            int removidas = banco.delete(DatabaseHelper.TABELA_TAREFA,
                    DatabaseHelper.COL_ID + " = ?", new String[]{String.valueOf(id)});
            banco.setTransactionSuccessful();
            return removidas;
        } finally {
            banco.endTransaction();
        }
    }

    public Tarefa buscarPorId(long id) {
        SQLiteDatabase banco = helper.getReadableDatabase();
        Cursor cursor = banco.query(DatabaseHelper.TABELA_TAREFA, null,
                DatabaseHelper.COL_ID + " = ?", new String[]{String.valueOf(id)},
                null, null, null);
        try {
            return cursor.moveToFirst() ? paraTarefa(cursor) : null;
        } finally {
            cursor.close();
        }
    }

    public List<Tarefa> listarTodas() {
        return consultar(null, null);
    }

    public List<Tarefa> listarPorAmbiente(String ambiente) {
        return consultar(DatabaseHelper.COL_AMBIENTE + " = ?", new String[]{ambiente});
    }

    // --------------------------------------------------- painel e check-in

    /**
     * Tarefas que o painel do dia exibe: as pendentes ou atrasadas, mais as que
     * já foram marcadas hoje, para que o usuário possa desfazer o check-in.
     */
    public List<Tarefa> listarDoDia() {
        List<Tarefa> doDia = new ArrayList<>();
        for (Tarefa tarefa : listarTodas()) {
            if (tarefa.estaPendente() || tarefa.foiConcluidaHoje()) {
                doDia.add(tarefa);
            }
        }
        Collections.sort(doDia, new Comparator<Tarefa>() {
            @Override
            public int compare(Tarefa primeira, Tarefa segunda) {
                int diferenca = prioridade(primeira) - prioridade(segunda);
                if (diferenca != 0) return diferenca;
                return primeira.getNome().compareToIgnoreCase(segunda.getNome());
            }
        });
        return doDia;
    }

    /** Atrasadas no topo, concluídas no fim. */
    private int prioridade(Tarefa tarefa) {
        if (tarefa.foiConcluidaHoje()) return 2;
        if (tarefa.estaAtrasada()) return 0;
        return 1;
    }

    /** Registra a conclusão: grava uma linha no histórico e atualiza a última execução. */
    public void registrarExecucao(Tarefa tarefa) {
        long hoje = Datas.hoje();
        SQLiteDatabase banco = helper.getWritableDatabase();
        banco.beginTransaction();
        try {
            ContentValues execucao = new ContentValues();
            execucao.put(DatabaseHelper.COL_EXEC_TAREFA_ID, tarefa.getId());
            execucao.put(DatabaseHelper.COL_EXEC_DATA, hoje);
            banco.insert(DatabaseHelper.TABELA_EXECUCAO, null, execucao);

            tarefa.setUltimaExecucao(hoje);
            banco.update(DatabaseHelper.TABELA_TAREFA, paraContentValues(tarefa),
                    DatabaseHelper.COL_ID + " = ?", new String[]{String.valueOf(tarefa.getId())});
            banco.setTransactionSuccessful();
        } finally {
            banco.endTransaction();
        }
    }

    /** Desfaz o check-in do dia e recalcula a última execução a partir do histórico. */
    public void desfazerExecucao(Tarefa tarefa) {
        SQLiteDatabase banco = helper.getWritableDatabase();
        banco.beginTransaction();
        try {
            banco.delete(DatabaseHelper.TABELA_EXECUCAO,
                    DatabaseHelper.COL_EXEC_TAREFA_ID + " = ? AND "
                            + DatabaseHelper.COL_EXEC_DATA + " = ?",
                    new String[]{String.valueOf(tarefa.getId()), String.valueOf(Datas.hoje())});

            tarefa.setUltimaExecucao(buscarUltimaExecucao(banco, tarefa.getId()));
            banco.update(DatabaseHelper.TABELA_TAREFA, paraContentValues(tarefa),
                    DatabaseHelper.COL_ID + " = ?", new String[]{String.valueOf(tarefa.getId())});
            banco.setTransactionSuccessful();
        } finally {
            banco.endTransaction();
        }
    }

    private long buscarUltimaExecucao(SQLiteDatabase banco, long tarefaId) {
        Cursor cursor = banco.query(DatabaseHelper.TABELA_EXECUCAO,
                new String[]{"MAX(" + DatabaseHelper.COL_EXEC_DATA + ")"},
                DatabaseHelper.COL_EXEC_TAREFA_ID + " = ?",
                new String[]{String.valueOf(tarefaId)}, null, null, null);
        try {
            return cursor.moveToFirst() ? cursor.getLong(0) : Tarefa.NUNCA_EXECUTADA;
        } finally {
            cursor.close();
        }
    }

    /** Datas das últimas conclusões, da mais recente para a mais antiga. */
    public List<Long> listarHistorico(long tarefaId, int limite) {
        SQLiteDatabase banco = helper.getReadableDatabase();
        Cursor cursor = banco.query(DatabaseHelper.TABELA_EXECUCAO,
                new String[]{DatabaseHelper.COL_EXEC_DATA},
                DatabaseHelper.COL_EXEC_TAREFA_ID + " = ?",
                new String[]{String.valueOf(tarefaId)}, null, null,
                DatabaseHelper.COL_EXEC_DATA + " DESC", String.valueOf(limite));
        List<Long> datas = new ArrayList<>();
        try {
            while (cursor.moveToNext()) datas.add(cursor.getLong(0));
        } finally {
            cursor.close();
        }
        return datas;
    }

    public int contarExecucoes(long tarefaId) {
        SQLiteDatabase banco = helper.getReadableDatabase();
        Cursor cursor = banco.rawQuery("SELECT COUNT(*) FROM " + DatabaseHelper.TABELA_EXECUCAO
                + " WHERE " + DatabaseHelper.COL_EXEC_TAREFA_ID + " = ?",
                new String[]{String.valueOf(tarefaId)});
        try {
            return cursor.moveToFirst() ? cursor.getInt(0) : 0;
        } finally {
            cursor.close();
        }
    }

    /** Validação: impede duas tarefas com o mesmo nome dentro do mesmo ambiente. */
    public boolean existeOutraComMesmoNome(String nome, String ambiente, long idIgnorado) {
        SQLiteDatabase banco = helper.getReadableDatabase();
        Cursor cursor = banco.query(DatabaseHelper.TABELA_TAREFA,
                new String[]{DatabaseHelper.COL_ID},
                DatabaseHelper.COL_NOME + " = ? COLLATE NOCASE AND "
                        + DatabaseHelper.COL_AMBIENTE + " = ? AND "
                        + DatabaseHelper.COL_ID + " <> ?",
                new String[]{nome, ambiente, String.valueOf(idIgnorado)}, null, null, null);
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public int contarPendentes(List<Tarefa> tarefas) {
        int total = 0;
        for (Tarefa tarefa : tarefas) {
            if (!tarefa.foiConcluidaHoje()) total++;
        }
        return total;
    }

    public int contarPendentesDoAmbiente(String ambiente) {
        int total = 0;
        for (Tarefa tarefa : listarPorAmbiente(ambiente)) {
            if (tarefa.estaPendente()) total++;
        }
        return total;
    }

    public int contarTotalDoAmbiente(String ambiente) {
        return listarPorAmbiente(ambiente).size();
    }

    // ------------------------------------------------------------ apoio

    private List<Tarefa> consultar(String selecao, String[] argumentos) {
        SQLiteDatabase banco = helper.getReadableDatabase();
        Cursor cursor = banco.query(DatabaseHelper.TABELA_TAREFA, null, selecao, argumentos,
                null, null, DatabaseHelper.COL_NOME + " COLLATE NOCASE ASC");
        List<Tarefa> tarefas = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                tarefas.add(paraTarefa(cursor));
            }
        } finally {
            cursor.close();
        }
        return tarefas;
    }

    private ContentValues paraContentValues(Tarefa tarefa) {
        ContentValues valores = new ContentValues();
        valores.put(DatabaseHelper.COL_NOME, tarefa.getNome());
        valores.put(DatabaseHelper.COL_AMBIENTE, tarefa.getAmbiente());
        valores.put(DatabaseHelper.COL_FREQUENCIA, tarefa.getFrequencia().name());
        valores.put(DatabaseHelper.COL_ULTIMA_EXECUCAO, tarefa.getUltimaExecucao());
        valores.put(DatabaseHelper.COL_CRIADA_EM, tarefa.getCriadaEm());
        return valores;
    }

    private Tarefa paraTarefa(Cursor cursor) {
        Tarefa tarefa = new Tarefa();
        tarefa.setId(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID)));
        tarefa.setNome(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NOME)));
        tarefa.setAmbiente(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_AMBIENTE)));
        tarefa.setFrequencia(Frequencia.porNome(
                cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FREQUENCIA))));
        tarefa.setUltimaExecucao(
                cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ULTIMA_EXECUCAO)));
        tarefa.setCriadaEm(cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_CRIADA_EM)));
        return tarefa;
    }
}
