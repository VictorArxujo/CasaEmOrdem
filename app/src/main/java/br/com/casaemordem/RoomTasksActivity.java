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

/** Tarefas de um ambiente específico, abertas a partir da tela de Ambientes. */
public class RoomTasksActivity extends AppCompatActivity implements TarefaAdapter.Ouvinte {
    public static final String EXTRA_AMBIENTE = "br.com.casaemordem.EXTRA_AMBIENTE";

    private TarefaDao dao;
    private TarefaAdapter adapter;
    private final List<Tarefa> tarefas = new ArrayList<>();
    private String ambiente;

    private RecyclerView lista;
    private View listaVazia;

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
        setContentView(R.layout.activity_room_tasks);

        ambiente = getIntent().getStringExtra(EXTRA_AMBIENTE);
        if (ambiente == null) {
            finish();
            return;
        }

        dao = new TarefaDao(this);
        ((TextView) findViewById(R.id.roomTitle)).setText(ambiente);

        adapter = new TarefaAdapter(tarefas, false, this);
        listaVazia = findViewById(R.id.roomEmptyView);
        lista = findViewById(R.id.roomTaskList);
        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.setAdapter(adapter);

        findViewById(R.id.backButton).setOnClickListener(view -> finish());
        findViewById(R.id.addTaskButton).setOnClickListener(view -> {
            // O ambiente da tela já segue para o formulário, dispensando a escolha manual.
            Intent intent = new Intent(this, NewTaskActivity.class);
            intent.putExtra(NewTaskActivity.EXTRA_AMBIENTE, ambiente);
            formulario.launch(intent);
        });
        Navegacao.configurar(this, R.id.navRooms);
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregar();
    }

    private void carregar() {
        tarefas.clear();
        tarefas.addAll(dao.listarPorAmbiente(ambiente));
        adapter.notifyDataSetChanged();

        boolean vazia = tarefas.isEmpty();
        listaVazia.setVisibility(vazia ? View.VISIBLE : View.GONE);
        lista.setVisibility(vazia ? View.GONE : View.VISIBLE);

        int pendentes = dao.contarPendentesDoAmbiente(ambiente);
        TextView resumo = findViewById(R.id.roomSubtitle);
        resumo.setText(vazia
                ? getString(R.string.ambiente_tarefas_vazio)
                : getString(R.string.ambiente_resumo,
                        getResources().getQuantityString(R.plurals.total_tarefas,
                                tarefas.size(), tarefas.size()),
                        getResources().getQuantityString(R.plurals.total_pendentes,
                                pendentes, pendentes)));
    }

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
