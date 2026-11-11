package br.com.casaemordem.util;

import android.content.Context;

import br.com.casaemordem.R;

/**
 * Regras de validação dos formulários, reunidas em um só lugar para que as telas
 * e as mensagens de erro fiquem consistentes. Cada método devolve a mensagem de
 * erro ou {@code null} quando o valor é aceito.
 */
public final class Validacao {
    public static final int NOME_TAREFA_MIN = 3;
    public static final int NOME_TAREFA_MAX = 60;
    public static final int NOME_AMBIENTE_MIN = 2;
    public static final int NOME_AMBIENTE_MAX = 30;

    private Validacao() {
    }

    public static String nomeDaTarefa(Context contexto, String nome) {
        String limpo = limpar(nome);
        if (limpo.isEmpty()) return contexto.getString(R.string.val_nome_tarefa_obrigatorio);
        return comprimento(contexto, limpo, NOME_TAREFA_MIN, NOME_TAREFA_MAX);
    }

    public static String nomeDoAmbiente(Context contexto, String nome) {
        String limpo = limpar(nome);
        if (limpo.isEmpty()) return contexto.getString(R.string.val_nome_ambiente_obrigatorio);
        return comprimento(contexto, limpo, NOME_AMBIENTE_MIN, NOME_AMBIENTE_MAX);
    }

    private static String comprimento(Context contexto, String valor, int minimo, int maximo) {
        if (valor.length() < minimo) {
            return contexto.getResources().getQuantityString(R.plurals.val_minimo, minimo, minimo);
        }
        if (valor.length() > maximo) {
            return contexto.getResources().getQuantityString(R.plurals.val_maximo, maximo, maximo);
        }
        if (!temAlgumaLetra(valor)) return contexto.getString(R.string.val_precisa_letras);
        return null;
    }

    /** Remove espaços nas pontas e colapsa espaços repetidos no meio do texto. */
    public static String limpar(String valor) {
        if (valor == null) return "";
        return valor.trim().replaceAll("\\s+", " ");
    }

    private static boolean temAlgumaLetra(String valor) {
        for (int i = 0; i < valor.length(); i++) {
            if (Character.isLetter(valor.charAt(i))) return true;
        }
        return false;
    }
}
