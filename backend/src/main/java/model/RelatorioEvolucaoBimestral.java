package model;

import java.math.BigDecimal;

public class RelatorioEvolucaoBimestral {

    private int numeroBimestre;
    private BigDecimal mediaGeral;

    public int getNumeroBimestre() {
        return numeroBimestre;
    }

    public void setNumeroBimestre(int numeroBimestre) {
        this.numeroBimestre = numeroBimestre;
    }

    public BigDecimal getMediaGeral() {
        return mediaGeral;
    }

    public void setMediaGeral(BigDecimal mediaGeral) {
        this.mediaGeral = mediaGeral;
    }
}