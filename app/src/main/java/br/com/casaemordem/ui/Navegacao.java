package br.com.casaemordem.ui;

import android.app.Activity;
import android.content.Intent;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import br.com.casaemordem.MainActivity;
import br.com.casaemordem.R;
import br.com.casaemordem.RoomsActivity;

/** Liga a barra inferior às telas principais, mantendo uma única instância de cada uma. */
public final class Navegacao {

    private Navegacao() {
    }

    /** {@code itemAtivo} é o id do menu da tela atual, ou 0 quando nenhuma aba corresponde. */
    public static void configurar(final Activity tela, final int itemAtivo) {
        BottomNavigationView barra = tela.findViewById(R.id.bottomNav);
        if (barra == null) return;

        // A aba atual é marcada antes do ouvinte para não disparar uma navegação.
        if (itemAtivo != 0) barra.setSelectedItemId(itemAtivo);

        barra.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == itemAtivo) return true;
            if (id == R.id.navToday) {
                abrir(tela, MainActivity.class);
                return true;
            }
            if (id == R.id.navRooms) {
                abrir(tela, RoomsActivity.class);
                return true;
            }
            return false;
        });
    }

    /** CLEAR_TOP com SINGLE_TOP evita empilhar cópias das telas ao alternar as abas. */
    private static void abrir(Activity origem, Class<?> destino) {
        Intent intent = new Intent(origem, destino);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        origem.startActivity(intent);
    }
}
