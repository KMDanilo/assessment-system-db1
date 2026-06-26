package model;

public class OpcaoQuestao {

    private Long idOpcao;
    private Long idQuestao;
    private String textoOpcao;
    private boolean correta;

    public OpcaoQuestao() {
    }

    public Long getIdOpcao() { return idOpcao; }
    public void setIdOpcao(Long idOpcao) { this.idOpcao = idOpcao; }
    public Long getIdQuestao() { return idQuestao; }
    public void setIdQuestao(Long idQuestao) { this.idQuestao = idQuestao; }
    public String getTextoOpcao() { return textoOpcao; }
    public void setTextoOpcao(String textoOpcao) { this.textoOpcao = textoOpcao; }
    public boolean isCorreta() { return correta; }
    public void setCorreta(boolean correta) { this.correta = correta; }
}