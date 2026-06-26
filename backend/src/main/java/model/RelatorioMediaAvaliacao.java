package model;

import java.math.BigDecimal;


public class RelatorioMediaAvaliacao {

    private String tituloAvaliacao;
    private BigDecimal mediaNotas;


    public String getTituloAvaliacao() {
        return tituloAvaliacao;
    }

    public void setTituloAvaliacao(String tituloAvaliacao) {
        this.tituloAvaliacao = tituloAvaliacao;
    }

    public BigDecimal getMediaNotas() {
        return mediaNotas;
    }

    public void setMediaNotas(BigDecimal mediaNotas) {
        this.mediaNotas = mediaNotas;
    }
}