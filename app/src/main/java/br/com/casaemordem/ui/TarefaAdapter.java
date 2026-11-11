package br.com.casaemordem.ui;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import br.com.casaemordem.R;
import br.com.casaemordem.model.Tarefa;

/** Lista de tarefas com check-in, usada no painel do dia e na tela de ambiente. */
public class TarefaAdapter extends RecyclerView.Adapter<TarefaAdapter.Holder> {

    /** Eventos que a Activity precisa tratar. */
    public interface Ouvinte {
        void aoAlternarConclusao(Tarefa tarefa, boolean concluida);

        void aoAbrirTarefa(Tarefa tarefa);
    }

    private final List<Tarefa> tarefas;
    private final boolean exibirAmbiente;
    private final Ouvinte ouvinte;

    public TarefaAdapter(List<Tarefa> tarefas, boolean exibirAmbiente, Ouvinte ouvinte) {
        this.tarefas = tarefas;
        this.exibirAmbiente = exibirAmbiente;
        this.ouvinte = ouvinte;
        setHasStableIds(true);
    }

    @Override
    public long getItemId(int posicao) {
        return tarefas.get(posicao).getId();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup pai, int tipo) {
        View linha = LayoutInflater.from(pai.getContext())
                .inflate(R.layout.item_tarefa, pai, false);
        return new Holder(linha);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int posicao) {
        holder.vincular(tarefas.get(posicao));
    }

    @Override
    public int getItemCount() {
        return tarefas.size();
    }

    class Holder extends RecyclerView.ViewHolder {
        private final CheckBox marcador;
        private final TextView nome;
        private final TextView detalhe;
        private final TextView situacao;

        Holder(View linha) {
            super(linha);
            marcador = linha.findViewById(R.id.itemCheck);
            nome = linha.findViewById(R.id.itemNome);
            detalhe = linha.findViewById(R.id.itemDetalhe);
            situacao = linha.findViewById(R.id.itemSituacao);
        }

        void vincular(final Tarefa tarefa) {
            nome.setText(tarefa.getNome());
            detalhe.setText(exibirAmbiente
                    ? itemView.getResources().getString(R.string.ambiente_resumo,
                            tarefa.getAmbiente(), tarefa.getFrequencia().getRotulo())
                    : tarefa.getFrequencia().getRotulo());
            situacao.setText(tarefa.descricaoStatus());

            boolean concluidaHoje = tarefa.foiConcluidaHoje();
            marcador.setChecked(concluidaHoje);
            marcador.setEnabled(tarefa.estaPendente() || concluidaHoje);
            // O clique é tratado aqui, e não em OnCheckedChangeListener, para que o
            // reaproveitamento de linhas não dispare o evento sozinho.
            marcador.setOnClickListener(botao ->
                    ouvinte.aoAlternarConclusao(tarefa, ((CheckBox) botao).isChecked()));
            itemView.setOnClickListener(view -> ouvinte.aoAbrirTarefa(tarefa));

            int estilo = nome.getPaintFlags();
            nome.setPaintFlags(concluidaHoje
                    ? estilo | Paint.STRIKE_THRU_TEXT_FLAG
                    : estilo & ~Paint.STRIKE_THRU_TEXT_FLAG);
            nome.setTextColor(ContextCompat.getColor(itemView.getContext(),
                    concluidaHoje ? R.color.muted : R.color.ink));
            situacao.setTextColor(ContextCompat.getColor(itemView.getContext(),
                    tarefa.estaAtrasada() ? R.color.coral : R.color.muted));
        }
    }
}
