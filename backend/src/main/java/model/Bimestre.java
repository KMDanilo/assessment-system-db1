package model;

import java.time.LocalDate;

public class Bimestre {

    private Long idBimestre;
    private Turma turma;
    private Integer numeroBimestre;
    private LocalDate dataInicio;
    private LocalDate dataFim;
    private StatusBimestreEnum status;

    public Bimestre() {
    }

    public Long getIdBimestre() { return idBimestre; }
    public void setIdBimestre(Long idBimestre) { this.idBimestre = idBimestre; }
    public Turma getTurma() { return turma; }
    public void setTurma(Turma turma) { this.turma = turma; }
    public Integer getNumeroBimestre() { return numeroBimestre; }
    public void setNumeroBimestre(Integer numeroBimestre) { this.numeroBimestre = numeroBimestre; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public StatusBimestreEnum getStatus() { return status; }
    public void setStatus(StatusBimestreEnum status) { this.status = status; }
}