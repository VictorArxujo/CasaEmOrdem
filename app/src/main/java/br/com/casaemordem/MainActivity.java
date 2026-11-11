package br.com.casaemordem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

import br.com.casaemordem.data.TarefaDao;
import br.com.casaemordem.model.Tarefa;
import br.com.casaemordem.ui.Navegacao;
import br.com.casaemordem.ui.TarefaAdapter;
import br.com.casaemordem.util.Datas;

/** Painel do dia: lista as tarefas pendentes ou atrasadas e recebe o check-in. */
public class MainActivity extends AppCompatActivity implements TarefaAdapter.Ouvinte {

    private TarefaDao dao;
    private TarefaAdapter adapter;
    private final List<Tarefa> tarefasDoDia = new ArrayList<>();

    private TextView resumoDoDia;
    private TextView dicaDoDia;
    private TextView contadorConcluidas;
    private View listaVazia;
    private RecyclerView lista;

    /** Recebe o resultado do formulário sem precisar de onActivityResult. */
    private final ActivityResultLauncher<Intent> formulario = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), resultado -> {
                if (resultado.getResultCode() == RESULT_OK && resultado.getData() != null) {
                    String mensagem = resultado.getData()
                            .getStringExtra(NewTaskActivity.EXTRA_MENSAGEM);
                    if (mensagem != null) avisar(mensagem);
                }
                carregar();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dao = new TarefaDao(this);
        resumoDoDia = findViewById(R.id.todaySummary);
        dicaDoDia = findViewById(R.id.todayHint);
        contadorConcluidas = findViewById(R.id.completedCount);
        listaVazia = findViewById(R.id.emptyView);

        ((TextView) findViewById(R.id.todayDate))
                .setText(Datas.formatarDiaPorExtenso(System.currentTimeMillis()));

        adapter = new TarefaAdapter(tarefasDoDia, true, this);
        lista = findViewById(R.id.taskList);
        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.setAdapter(adapter);

        findViewById(R.id.addTaskButton).setOnClickListener(view ->
                formulario.launch(new Intent(this, NewTaskActivity.class)));
        Navegacao.configurar(this, R.id.navToday);
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregar();
    }

    /** Relê o banco para refletir alterações feitas nas outras telas. */
    private void carregar() {
        tarefasDoDia.clear();
        tarefasDoDia.addAll(dao.listarDoDia());
        adapter.notifyDataSetChanged();

        boolean vazia = tarefasDoDia.isEmpty();
        listaVazia.setVisibility(vazia ? View.VISIBLE : View.GONE);
        lista.setVisibility(vazia ? View.GONE : View.VISIBLE);
        atualizarResumo();
    }

    private void atualizarResumo() {
        int total = tarefasDoDia.size();
        int pendentes = dao.contarPendentes(tarefasDoDia);
        int concluidas = total - pendentes;

        if (total == 0) {
            resumoDoDia.setText(R.string.painel_nada_pendente);
            dicaDoDia.setText(R.string.painel_dica_vazio);
        } else if (pendentes == 0) {
            resumoDoDia.setText(R.string.painel_tudo_feito);
            dicaDoDia.setText(R.string.painel_dica_tudo_feito);
        } else {
            resumoDoDia.setText(getResources()
                    .getQuantityString(R.plurals.painel_resumo, pendentes, pendentes));
            dicaDoDia.setText(R.string.painel_dica_pendente);
        }
        contadorConcluidas.setText(getString(R.string.painel_progresso, concluidas, total));
    }

    /** Check-in: grava a data da execução no banco e recarrega o painel. */
    @Override
    public void aoAlternarConclusao(Tarefa tarefa, boolean concluida) {
        if (concluida) {
            dao.registrarExecucao(tarefa);
        } else {
            dao.desfazerExecucao(tarefa);
        }
        carregar();
    }

    @Override
    public void aoAbrirTarefa(Tarefa tarefa) {
        Intent intent = new Intent(this, NewTaskActivity.class);
        intent.putExtra(NewTaskActivity.EXTRA_TAREFA_ID, tarefa.getId());
        formulario.launch(intent);
    }

    private void avisar(String mensagem) {
        Snackbar.make(findViewById(android.R.id.content), mensagem, Snackbar.LENGTH_SHORT).show();
    }
}
