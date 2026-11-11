package br.com.casaemordem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

import android.widget.TextView;

import br.com.casaemordem.data.AmbienteDao;
import br.com.casaemordem.data.TarefaDao;
import br.com.casaemordem.model.Frequencia;
import br.com.casaemordem.model.Tarefa;
import br.com.casaemordem.ui.Navegacao;
import br.com.casaemordem.util.Datas;
import br.com.casaemordem.util.Validacao;

/**
 * Formulário de tarefa. A mesma tela atende o cadastro e a edição: quando recebe
 * um identificador, carrega a tarefa do banco, mostra o histórico e habilita a exclusão.
 */
public class NewTaskActivity extends AppCompatActivity {
    public static final String EXTRA_AMBIENTE = "br.com.casaemordem.EXTRA_AMBIENTE";
    public static final String EXTRA_TAREFA_ID = "br.com.casaemordem.EXTRA_TAREFA_ID";
    public static final String EXTRA_MENSAGEM = "br.com.casaemordem.EXTRA_MENSAGEM";

    private static final int EXECUCOES_EXIBIDAS = 5;

    private TarefaDao tarefaDao;
    private AmbienteDao ambienteDao;
    private Tarefa tarefaEmEdicao;
    private List<String> ambientesDisponiveis;

    private TextInputLayout caixaNome;
    private TextInputEditText campoNome;
    private TextInputLayout caixaAmbiente;
    private MaterialAutoCompleteTextView campoAmbiente;
    private MaterialAutoCompleteTextView campoFrequencia;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_task);

        tarefaDao = new TarefaDao(this);
        ambienteDao = new AmbienteDao(this);

        caixaNome = findViewById(R.id.taskNameLayout);
        campoNome = findViewById(R.id.taskName);
        caixaAmbiente = findViewById(R.id.roomLayout);
        campoAmbiente = findViewById(R.id.roomSpinner);
        campoFrequencia = findViewById(R.id.frequencySpinner);

        ambientesDisponiveis = ambienteDao.listarNomes();
        campoAmbiente.setSimpleItems(ambientesDisponiveis.toArray(new String[0]));
        campoFrequencia.setSimpleItems(Frequencia.rotulos());
        campoFrequencia.setText(Frequencia.PONTUAL.getRotulo(), false);

        // O erro some assim que o usuário começa a corrigir o campo.
        campoNome.setOnFocusChangeListener((view, temFoco) -> {
            if (temFoco) caixaNome.setError(null);
        });
        campoAmbiente.setOnItemClickListener((pai, view, posicao, id) ->
                caixaAmbiente.setError(null));

        // Sem nenhum ambiente cadastrado não há como classificar a tarefa.
        if (ambientesDisponiveis.isEmpty()) {
            caixaAmbiente.setError(getString(R.string.erro_sem_ambientes));
            findViewById(R.id.saveTaskButton).setEnabled(false);
        }

        long idRecebido = getIntent().getLongExtra(EXTRA_TAREFA_ID, 0L);
        if (idRecebido > 0) {
            prepararEdicao(idRecebido);
        } else {
            prepararCadastro();
        }

        findViewById(R.id.backButton).setOnClickListener(view -> finish());
        findViewById(R.id.saveTaskButton).setOnClickListener(view -> salvar());
        findViewById(R.id.deleteTaskButton).setOnClickListener(view -> confirmarExclusao());
        Navegacao.configurar(this, 0);
    }

    /** Cadastro novo, já posicionado no ambiente de origem quando houver. */
    private void prepararCadastro() {
        ((TextView) findViewById(R.id.formTitle)).setText(R.string.form_titulo_nova);
        ((TextView) findViewById(R.id.formSubtitle)).setText(R.string.form_sub_nova);
        findViewById(R.id.deleteTaskButton).setVisibility(View.GONE);

        String ambienteDeOrigem = getIntent().getStringExtra(EXTRA_AMBIENTE);
        if (ambienteDeOrigem != null) {
            campoAmbiente.setText(ambienteDeOrigem, false);
        } else if (ambientesDisponiveis.size() == 1) {
            campoAmbiente.setText(ambientesDisponiveis.get(0), false);
        }
    }

    private void prepararEdicao(long idDaTarefa) {
        tarefaEmEdicao = tarefaDao.buscarPorId(idDaTarefa);
        if (tarefaEmEdicao == null) {
            prepararCadastro();
            return;
        }
        ((TextView) findViewById(R.id.formTitle)).setText(R.string.form_titulo_editar);
        ((TextView) findViewById(R.id.formSubtitle)).setText(R.string.form_sub_editar);
        campoNome.setText(tarefaEmEdicao.getNome());
        campoAmbiente.setText(tarefaEmEdicao.getAmbiente(), false);
        campoFrequencia.setText(tarefaEmEdicao.getFrequencia().getRotulo(), false);
        exibirHistorico(idDaTarefa);
    }

    private void exibirHistorico(long idDaTarefa) {
        MaterialCardView cartao = findViewById(R.id.historyCard);
        TextView texto = findViewById(R.id.historyText);
        cartao.setVisibility(View.VISIBLE);

        List<Long> datas = tarefaDao.listarHistorico(idDaTarefa, EXECUCOES_EXIBIDAS);
        if (datas.isEmpty()) {
            texto.setText(R.string.historico_vazio);
            return;
        }
        int total = tarefaDao.contarExecucoes(idDaTarefa);
        StringBuilder resumo = new StringBuilder(
                getResources().getQuantityString(R.plurals.historico_total, total, total));
        for (Long data : datas) {
            resumo.append(getString(R.string.historico_item, Datas.formatarCurto(data)));
        }
        if (total > datas.size()) {
            resumo.append(getString(R.string.historico_mais, total - datas.size()));
        }
        texto.setText(resumo.toString());
    }

    /** Valida os campos e grava. A primeira mensagem de erro leva o foco para o campo. */
    private void salvar() {
        String nome = Validacao.limpar(String.valueOf(campoNome.getText()));
        String ambiente = Validacao.limpar(String.valueOf(campoAmbiente.getText()));

        String erroNome = Validacao.nomeDaTarefa(this, nome);
        if (erroNome != null) {
            caixaNome.setError(erroNome);
            campoNome.requestFocus();
            return;
        }
        if (ambiente.isEmpty() || !ambientesDisponiveis.contains(ambiente)) {
            caixaAmbiente.setError(getString(R.string.erro_ambiente_invalido));
            return;
        }
        long idAtual = tarefaEmEdicao == null ? 0L : tarefaEmEdicao.getId();
        if (tarefaDao.existeOutraComMesmoNome(nome, ambiente, idAtual)) {
            caixaNome.setError(getString(R.string.erro_tarefa_duplicada, ambiente));
            campoNome.requestFocus();
            return;
        }
        caixaNome.setError(null);
        caixaAmbiente.setError(null);

        Frequencia frequencia = Frequencia.porRotulo(String.valueOf(campoFrequencia.getText()));
        String mensagem;
        if (tarefaEmEdicao == null) {
            tarefaDao.inserir(new Tarefa(nome, ambiente, frequencia));
            mensagem = getString(R.string.tarefa_adicionada);
        } else {
            tarefaEmEdicao.setNome(nome);
            tarefaEmEdicao.setAmbiente(ambiente);
            tarefaEmEdicao.setFrequencia(frequencia);
            tarefaDao.atualizar(tarefaEmEdicao);
            mensagem = getString(R.string.tarefa_atualizada);
        }
        encerrarCom(mensagem);
    }

    private void confirmarExclusao() {
        if (tarefaEmEdicao == null) return;
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.tarefa_excluir_titulo)
                .setMessage(getString(R.string.tarefa_excluir_msg, tarefaEmEdicao.getNome()))
                .setNegativeButton(R.string.acao_cancelar, null)
                .setPositiveButton(R.string.acao_excluir, (janela, botao) -> {
                    tarefaDao.excluir(tarefaEmEdicao.getId());
                    encerrarCom(getString(R.string.tarefa_excluida));
                })
                .show();
    }

    /** Devolve o resultado para a tela que abriu o formulário. */
    private void encerrarCom(String mensagem) {
        Intent resultado = new Intent();
        resultado.putExtra(EXTRA_MENSAGEM, mensagem);
        setResult(RESULT_OK, resultado);
        finish();
    }
}
