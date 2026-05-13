package br.com.ac2;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ReceitaAdapter extends RecyclerView.Adapter<ReceitaAdapter.ViewHolder> {

    public interface ReceitaListener {
        void onEditar(receita r);
        void onExcluir(receita r);
    }

    List<receita> lista;
    Context context;
    ReceitaListener listener;

    public ReceitaAdapter(List<receita> lista, Context context, ReceitaListener listener) {
        this.lista = lista;
        this.context = context;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_receita, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        receita r = lista.get(position);

        holder.textNome.setText(r.getNomeReceita());
        holder.textCategoria.setText("Categoria: " + r.getCategoria());
        holder.textTempo.setText("Tempo: " + r.getTempo() + " min");
        holder.textIngredientes.setText("Ingredientes: " + r.getIngredientes());
        holder.textNivel.setText("Dificuldade: " + r.getNivel());
        holder.textFavorita.setVisibility(r.isReceitaFavorita() ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> listener.onEditar(r));

        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Excluir receita")
                    .setMessage("Deseja mesmo excluir isso?????")
                    .setPositiveButton("Excluir", (d, w) -> listener.onExcluir(r))
                    .setNegativeButton("Cancelar", null)
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textNome, textCategoria, textTempo, textIngredientes, textNivel, textFavorita;

        ViewHolder(View v) {
            super(v);
            textNome = v.findViewById(R.id.textNome);
            textCategoria = v.findViewById(R.id.textCategoria);
            textTempo = v.findViewById(R.id.textTempo);
            textIngredientes = v.findViewById(R.id.textIngredientes);
            textNivel = v.findViewById(R.id.textNivel);
            textFavorita = v.findViewById(R.id.textFavorita);
        }
    }
}
