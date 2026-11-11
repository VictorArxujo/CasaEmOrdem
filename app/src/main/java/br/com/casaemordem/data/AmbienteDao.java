package br.com.casaemordem.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;
import java.util.List;

/** Acesso aos ambientes da casa, que passaram a ser cadastrados pelo usuário. */
public class AmbienteDao {
    private final DatabaseHelper helper;

    public AmbienteDao(Context context) {
        this.helper = new DatabaseHelper(context.getApplicationContext());
    }

    public List<String> listarNomes() {
        SQLiteDatabase banco = helper.getReadableDatabase();
        Cursor cursor = banco.query(DatabaseHelper.TABELA_AMBIENTE,
                new String[]{DatabaseHelper.COL_AMBIENTE_NOME}, null, null, null, null,
                DatabaseHelper.COL_AMBIENTE_NOME + " COLLATE NOCASE ASC");
        List<String> nomes = new ArrayList<>();
        try {
            while (cursor.moveToNext()) {
                nomes.add(cursor.getString(0));
            }
        } finally {
            cursor.close();
        }
        return nomes;
    }

    public boolean existe(String nome) {
        SQLiteDatabase banco = helper.getReadableDatabase();
        Cursor cursor = banco.query(DatabaseHelper.TABELA_AMBIENTE,
                new String[]{DatabaseHelper.COL_ID},
                DatabaseHelper.COL_AMBIENTE_NOME + " = ? COLLATE NOCASE",
                new String[]{nome}, null, null, null);
        try {
            return cursor.moveToFirst();
        } finally {
            cursor.close();
        }
    }

    public long inserir(String nome) {
        ContentValues valores = new ContentValues();
        valores.put(DatabaseHelper.COL_AMBIENTE_NOME, nome);
        valores.put(DatabaseHelper.COL_AMBIENTE_CRIADO_EM, System.currentTimeMillis());
        return helper.getWritableDatabase().insert(DatabaseHelper.TABELA_AMBIENTE, null, valores);
    }

    /** Renomeia o ambiente e propaga o novo nome para as tarefas, numa única transação. */
    public void renomear(String nomeAtual, String nomeNovo) {
        SQLiteDatabase banco = helper.getWritableDatabase();
        banco.beginTransaction();
        try {
            ContentValues ambiente = new ContentValues();
            ambiente.put(DatabaseHelper.COL_AMBIENTE_NOME, nomeNovo);
            banco.update(DatabaseHelper.TABELA_AMBIENTE, ambiente,
                    DatabaseHelper.COL_AMBIENTE_NOME + " = ?", new String[]{nomeAtual});

            ContentValues tarefas = new ContentValues();
            tarefas.put(DatabaseHelper.COL_AMBIENTE, nomeNovo);
            banco.update(DatabaseHelper.TABELA_TAREFA, tarefas,
                    DatabaseHelper.COL_AMBIENTE + " = ?", new String[]{nomeAtual});
            banco.setTransactionSuccessful();
        } finally {
            banco.endTransaction();
        }
    }

    public int excluir(String nome) {
        return helper.getWritableDatabase().delete(DatabaseHelper.TABELA_AMBIENTE,
                DatabaseHelper.COL_AMBIENTE_NOME + " = ?", new String[]{nome});
    }
}
