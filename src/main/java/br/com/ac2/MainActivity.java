package br.com.ac2;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements ReceitaAdapter.ReceitaListener {

    EditText editNome, editTempo, editIngredientes;
    Spinner spinnerCategoria, spinnerNivel, spinnerFiltro;
    CheckBox checkFavorita;
    Button btnSalvar;
    RecyclerView recyclerReceitas;

    FirebaseFirestore db;
    List<receita> listaReceitas = new ArrayList<>();
    List<receita> listaFiltrada = new ArrayList<>();
    ReceitaAdapter adapter;
    String idEditando = null; // Coloquei para ele saber quando é editado ou salvo igual AC1
    ArrayAdapter<String> adCateg, adNivel;

    String[] categorias = {"Doce", "Salgada", "Bebida", "Massa", "Sobremesa"};
    String[] niveis = {"Fácil", "Médio", "Dificil"};
    String[] categoriasFiltro = {"Todas", "Doce", "Salgada", "Bebida", "Massa", "Sobremesa"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = FirebaseFirestore.getInstance();

        editNome = findViewById(R.id.editNome);
        editTempo = findViewById(R.id.editTempo);
        editIngredientes = findViewById(R.id.editIngredientes);
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        spinnerNivel = findViewById(R.id.spinnerNivel);
        spinnerFiltro = findViewById(R.id.spinnerFiltro);
        checkFavorita = findViewById(R.id.checkFavorita);
        btnSalvar = findViewById(R.id.btnSalvar);
        recyclerReceitas = findViewById(R.id.recyclerReceitas);

        adCateg = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categorias);
        adCateg.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(adCateg);

        adNivel = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, niveis);
        adNivel.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerNivel.setAdapter(adNivel);

        ArrayAdapter<String> adFiltro = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoriasFiltro);
        adFiltro.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltro.setAdapter(adFiltro);

        recyclerReceitas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ReceitaAdapter(listaFiltrada, this, this);
        recyclerReceitas.setAdapter(adapter);

        btnSalvar.setOnClickListener(v -> salvar());

        spinnerFiltro.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filtrar();
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        carregarReceitas();
    }

    void carregarReceitas() {
        db.collection("receitas").get().addOnSuccessListener(snapshots -> {
            listaReceitas.clear();
            for (QueryDocumentSnapshot doc : snapshots) {
                receita r = doc.toObject(receita.class);
                r.setId(doc.getId());
                listaReceitas.add(r);
            }
            filtrar();
        });
    }

    void filtrar() {
        String filtro = spinnerFiltro.getSelectedItem().toString();
        listaFiltrada.clear();
        for (receita r : listaReceitas) {
            if (filtro.equals("Todas") || filtro.equals(r.getCategoria())) {
                listaFiltrada.add(r);
            }
        }
        adapter.notifyDataSetChanged(); // Sem ele precisa clicar em nome para aparecer o filtro, não sei
    }

    void salvar() {
        String nome = editNome.getText().toString().trim();
        String tempoStr = editTempo.getText().toString().trim();
        String ingredientes = editIngredientes.getText().toString().trim();

        if (nome.isEmpty()) {
            editNome.setError("Informe o nome");
            return;
        }
        if (tempoStr.isEmpty()) {
            editTempo.setError("Informe o tempo");
            return;
        }
        if (ingredientes.isEmpty()) {
            editIngredientes.setError("Informe os ingredientes");
            return;
        }

        Map<String, Object> dados = new HashMap<>();
        dados.put("nomeReceita", nome);
        dados.put("categoria", spinnerCategoria.getSelectedItem().toString());
        dados.put("tempo", Float.parseFloat(tempoStr));
        dados.put("ingredientes", ingredientes);
        dados.put("nivel", spinnerNivel.getSelectedItem().toString());
        dados.put("receitaFavorita", checkFavorita.isChecked());

        if (idEditando != null) {
            db.collection("receitas").document(idEditando).set(dados)
                    .addOnSuccessListener(u -> {
                        Toast.makeText(this, "Receita atualizada", Toast.LENGTH_SHORT).show();
                        limpar();
                        carregarReceitas();
                    });
        } else {
            db.collection("receitas").add(dados)
                    .addOnSuccessListener(u -> {
                        Toast.makeText(this, "Receita salva", Toast.LENGTH_SHORT).show();
                        limpar();
                        carregarReceitas();
                    });
        }
    }

    void limpar() {
        idEditando = null;
        editNome.setText("");
        editTempo.setText("");
        editIngredientes.setText("");
        spinnerCategoria.setSelection(0);
        spinnerNivel.setSelection(0);
        checkFavorita.setChecked(false);
        btnSalvar.setText("Salvar");
    }

    @Override
    public void onEditar(receita r) {
        idEditando = r.getId();
        editNome.setText(r.getNomeReceita());
        editTempo.setText(String.valueOf((int) r.getTempo()));
        editIngredientes.setText(r.getIngredientes());
        checkFavorita.setChecked(r.isReceitaFavorita());

        spinnerCategoria.setSelection(adCateg.getPosition(r.getCategoria()));
        spinnerNivel.setSelection(adNivel.getPosition(r.getNivel()));
        btnSalvar.setText("Atualizar");
    }

    @Override
    public void onExcluir(receita r) {
        db.collection("receitas").document(r.getId()).delete()
                .addOnSuccessListener(u -> {
                    Toast.makeText(this, "Receita excluída!", Toast.LENGTH_SHORT).show();
                    carregarReceitas();
                });
    }
}
