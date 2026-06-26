package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

public class RealizacaoAvaliacao {

    private Long idRealizacao;
    private Avaliacao avaliacao;
    private Aluno aluno;
    private LocalDateTime dataHoraInicio;
    private LocalDateTime dataHoraFim;
    private BigDecimal notaObtidaTotal;
    private StatusRealizacaoEnum statusRealizacao;

    public RealizacaoAvaliacao() {
    }

    public Date getDataHoraFimAsDate() {
        if (this.dataHoraFim == null) {
            return null;
        }
        return Date.from(this.dataHoraFim.atZone(ZoneId.systemDefault()).toInstant());
    }

    public Long getIdRealizacao() { return idRealizacao; }
    public void setIdRealizacao(Long idRealizacao) { this.idRealizacao = idRealizacao; }
    public Avaliacao getAvaliacao() { return avaliacao; }
    public void setAvaliacao(Avaliacao avaliaco) { this.avaliacao = avaliaco; }
    public Aluno getAluno() { return aluno; }
    public void setAluno(Aluno aluno) { this.aluno = aluno; }
    public LocalDateTime getDataHoraInicio() { return dataHoraInicio; }
    public void setDataHoraInicio(LocalDateTime dataHoraInicio) { this.dataHoraInicio = dataHoraInicio; }
    public LocalDateTime getDataHoraFim() { return dataHoraFim; }
    public void setDataHoraFim(LocalDateTime dataHoraFim) { this.dataHoraFim = dataHoraFim; }
    public BigDecimal getNotaObtidaTotal() { return notaObtidaTotal; }
    public void setNotaObtidaTotal(BigDecimal notaObtidaTotal) { this.notaObtidaTotal = notaObtidaTotal; }
    public StatusRealizacaoEnum getStatusRealizacao() { return statusRealizacao; }
    public void setStatusRealizacao(StatusRealizacaoEnum statusRealizacao) { this.statusRealizacao = statusRealizacao; }
}