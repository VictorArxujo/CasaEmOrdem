package br.com.casaemordem.ui;

import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import br.com.casaemordem.R;

/** Lista de ambientes da casa, com o resumo de tarefas e o atalho de edição. */
public class AmbienteAdapter extends RecyclerView.Adapter<AmbienteAdapter.Holder> {

    /** Ambiente e seus totais, montados pela Activity a partir do banco. */
    public static class ResumoAmbiente {
        public final String nome;
        public final int total;
        public final int pendentes;

        public ResumoAmbiente(String nome, int total, int pendentes) {
            this.nome = nome;
            this.total = total;
            this.pendentes = pendentes;
        }
    }

    public interface Ouvinte {
        void aoAbrirAmbiente(ResumoAmbiente ambiente);

        void aoEditarAmbiente(ResumoAmbiente ambiente);
    }

    private final List<ResumoAmbiente> ambientes;
    private final Ouvinte ouvinte;

    public AmbienteAdapter(List<ResumoAmbiente> ambientes, Ouvinte ouvinte) {
        this.ambientes = ambientes;
        this.ouvinte = ouvinte;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup pai, int tipo) {
        View linha = LayoutInflater.from(pai.getContext())
                .inflate(R.layout.item_ambiente, pai, false);
        return new Holder(linha);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int posicao) {
        holder.vincular(ambientes.get(posicao));
    }

    @Override
    public int getItemCount() {
        return ambientes.size();
    }

    class Holder extends RecyclerView.ViewHolder {
        private final TextView nome;
        private final TextView resumo;
        private final View editar;

        Holder(View linha) {
            super(linha);
            nome = linha.findViewById(R.id.ambienteNome);
            resumo = linha.findViewById(R.id.ambienteResumo);
            editar = linha.findViewById(R.id.ambienteEditar);
        }

        void vincular(final ResumoAmbiente ambiente) {
            nome.setText(ambiente.nome);
            Resources recursos = itemView.getResources();
            if (ambiente.total == 0) {
                resumo.setText(R.string.ambiente_sem_tarefas);
            } else {
                resumo.setText(recursos.getString(R.string.ambiente_resumo,
                        recursos.getQuantityString(R.plurals.total_tarefas,
                                ambiente.total, ambiente.total),
                        recursos.getQuantityString(R.plurals.total_pendentes,
                                ambiente.pendentes, ambiente.pendentes)));
            }
            itemView.setOnClickListener(view -> ouvinte.aoAbrirAmbiente(ambiente));
            editar.setOnClickListener(view -> ouvinte.aoEditarAmbiente(ambiente));
        }
    }
}
