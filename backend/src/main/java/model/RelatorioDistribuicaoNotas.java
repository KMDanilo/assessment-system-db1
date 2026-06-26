package model;

public class RelatorioDistribuicaoNotas {

    private String tituloAvaliacao;
    private String faixaDeNota;
    private int quantidadeAlunos;

    public String getTituloAvaliacao() {
        return tituloAvaliacao;
    }

    public void setTituloAvaliacao(String tituloAvaliacao) {
        this.tituloAvaliacao = tituloAvaliacao;
    }

    public String getFaixaDeNota() {
        return faixaDeNota;
    }

    public void setFaixaDeNota(String faixaDeNota) {
        this.faixaDeNota = faixaDeNota;
    }

    public int getQuantidadeAlunos() {
        return quantidadeAlunos;
    }

    public void setQuantidadeAlunos(int quantidadeAlunos) {
        this.quantidadeAlunos = quantidadeAlunos;
    }
}