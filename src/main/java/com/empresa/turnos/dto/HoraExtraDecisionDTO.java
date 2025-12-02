package com.empresa.turnos.dto;

import jakarta.validation.constraints.NotNull;

public class HoraExtraDecisionDTO {
    public enum Decision { APROBAR, RECHAZAR }

    @NotNull
    private Decision decision;

    // opcional: cuando apruebas puedes fijar menos de los detectados
    private Integer minutosAprobados;

    // opcional: para rechazo
    private String motivo;

    public Decision getDecision() { return decision; }
    public void setDecision(Decision decision) { this.decision = decision; }
    public Integer getMinutosAprobados() { return minutosAprobados; }
    public void setMinutosAprobados(Integer minutosAprobados) { this.minutosAprobados = minutosAprobados; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
}
