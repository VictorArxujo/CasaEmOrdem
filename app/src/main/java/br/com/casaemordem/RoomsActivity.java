package br.com.casaemordem;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

import br.com.casaemordem.data.AmbienteDao;
import br.com.casaemordem.data.TarefaDao;
import br.com.casaemordem.ui.AmbienteAdapter;
import br.com.casaemordem.ui.Navegacao;
import br.com.casaemordem.util.Validacao;

/** Ambientes da casa: resumo de tarefas de cada cômodo e cadastro dos próprios ambientes. */
public class RoomsActivity extends AppCompatActivity implements AmbienteAdapter.Ouvinte {

    private TarefaDao tarefaDao;
    private AmbienteDao ambienteDao;
    private AmbienteAdapter adapter;
    private final List<AmbienteAdapter.ResumoAmbiente> ambientes = new ArrayList<>();

    private RecyclerView lista;
    private View listaVazia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rooms);

        tarefaDao = new TarefaDao(this);
        ambienteDao = new AmbienteDao(this);
        adapter = new AmbienteAdapter(ambientes, this);

        listaVazia = findViewById(R.id.roomsEmptyView);
        lista = findViewById(R.id.roomList);
        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.setAdapter(adapter);

        findViewById(R.id.addRoomButton).setOnClickListener(view -> abrirDialogo(null));
        Navegacao.configurar(this, R.id.navRooms);
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregar();
    }

    private void carregar() {
        ambientes.clear();
        int pendentesNoTotal = 0;
        for (String ambiente : ambienteDao.listarNomes()) {
            int total = tarefaDao.contarTotalDoAmbiente(ambiente);
            int pendentes = tarefaDao.contarPendentesDoAmbiente(ambiente);
            pendentesNoTotal += pendentes;
            ambientes.add(new AmbienteAdapter.ResumoAmbiente(ambiente, total, pendentes));
        }
        adapter.notifyDataSetChanged();

        boolean vazia = ambientes.isEmpty();
        listaVazia.setVisibility(vazia ? View.VISIBLE : View.GONE);
        lista.setVisibility(vazia ? View.GONE : View.VISIBLE);

        TextView resumo = findViewById(R.id.roomsSummary);
        resumo.setText(pendentesNoTotal == 0
                ? getString(R.string.ambientes_sem_pendentes)
                : getResources().getQuantityString(R.plurals.ambientes_pendentes_casa,
                        pendentesNoTotal, pendentesNoTotal));
    }

    @Override
    public void aoAbrirAmbiente(AmbienteAdapter.ResumoAmbiente ambiente) {
        Intent intent = new Intent(this, RoomTasksActivity.class);
        intent.putExtra(RoomTasksActivity.EXTRA_AMBIENTE, ambiente.nome);
        startActivity(intent);
    }

    @Override
    public void aoEditarAmbiente(AmbienteAdapter.ResumoAmbiente ambiente) {
        abrirDialogo(ambiente);
    }

    /**
     * Um mesmo diálogo serve para criar e editar. A validação roda no clique do botão,
     * sem fechar a janela, para que o usuário possa corrigir o valor na hora.
     */
    private void abrirDialogo(final AmbienteAdapter.ResumoAmbiente emEdicao) {
        View conteudo = LayoutInflater.from(this).inflate(R.layout.dialog_ambiente, null);
        final TextInputLayout caixa = conteudo.findViewById(R.id.ambienteNomeLayout);
        final TextInputEditText campo = conteudo.findViewById(R.id.ambienteNomeCampo);
        if (emEdicao != null) campo.setText(emEdicao.nome);

        MaterialAlertDialogBuilder construtor = new MaterialAlertDialogBuilder(this)
                .setTitle(emEdicao == null ? R.string.ambiente_dialogo_novo : R.string.ambiente_dialogo_editar)
                .setView(conteudo)
                .setNegativeButton(R.string.acao_cancelar, null)
                .setPositiveButton(R.string.acao_salvar, null);
        if (emEdicao != null) construtor.setNeutralButton(R.string.acao_excluir, null);

        final AlertDialog dialogo = construtor.create();
        dialogo.setOnShowListener(janela -> {
            dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(botao -> {
                String nome = Validacao.limpar(String.valueOf(campo.getText()));
                String erro = Validacao.nomeDoAmbiente(this, nome);
                boolean mudouDeNome = emEdicao == null || !nome.equalsIgnoreCase(emEdicao.nome);
                if (erro == null && mudouDeNome && ambienteDao.existe(nome)) {
                    erro = getString(R.string.erro_ambiente_duplicado);
                }
                if (erro != null) {
                    caixa.setError(erro);
                    return;
                }
                caixa.setError(null);
                if (emEdicao == null) {
                    ambienteDao.inserir(nome);
                    avisar(getString(R.string.ambiente_criado));
                } else {
                    ambienteDao.renomear(emEdicao.nome, nome);
                    avisar(getString(R.string.ambiente_atualizado));
                }
                dialogo.dismiss();
                carregar();
            });

            if (emEdicao != null) {
                dialogo.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(botao -> {
                    dialogo.dismiss();
                    confirmarExclusao(emEdicao);
                });
            }
        });
        dialogo.show();
    }

    /** Um ambiente com tarefas não pode ser excluído, para não deixar tarefas órfãs. */
    private void confirmarExclusao(final AmbienteAdapter.ResumoAmbiente ambiente) {
        if (ambiente.total > 0) {
            avisar(getResources().getQuantityString(R.plurals.ambiente_bloqueado,
                    ambiente.total, ambiente.total));
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.ambiente_dialogo_excluir_titulo)
                .setMessage(getString(R.string.ambiente_dialogo_excluir_msg, ambiente.nome))
                .setNegativeButton(R.string.acao_cancelar, null)
                .setPositiveButton(R.string.acao_excluir, (janela, botao) -> {
                    ambienteDao.excluir(ambiente.nome);
                    avisar(getString(R.string.ambiente_excluido));
                    carregar();
                })
                .show();
    }

    private void avisar(String mensagem) {
        Snackbar.make(findViewById(android.R.id.content), mensagem, Snackbar.LENGTH_LONG).show();
    }
}
