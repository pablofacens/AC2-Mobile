package br.com.ac2;

public class receita {

    private String id;
    private String nomeReceita;
    private String categoria;
    private float tempo;
    private String ingredientes;
    private String nivel;
    private boolean receitaFavorita;

    public receita() {}

    public receita(String id, String nomeReceita, String categoria, float tempo, String ingredientes, String nivel, boolean receitaFavorita) {
        this.id = id;
        this.nomeReceita = nomeReceita;
        this.categoria = categoria;
        this.tempo = tempo;
        this.ingredientes = ingredientes;
        this.nivel = nivel;
        this.receitaFavorita = receitaFavorita;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNomeReceita() { return nomeReceita; }
    public void setNomeReceita(String nomeReceita) { this.nomeReceita = nomeReceita; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public float getTempo() { return tempo; }
    public void setTempo(float tempo) { this.tempo = tempo; }
    public String getIngredientes() { return ingredientes; }
    public void setIngredientes(String ingredientes) { this.ingredientes = ingredientes; }
    public String getNivel() { return nivel; }
    public void setNivel(String nivel) { this.nivel = nivel; }
    public boolean isReceitaFavorita() { return receitaFavorita; }
    public void setReceitaFavorita(boolean receitaFavorita) { this.receitaFavorita = receitaFavorita; }

}
