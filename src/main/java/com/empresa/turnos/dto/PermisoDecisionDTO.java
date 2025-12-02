package com.empresa.turnos.dto;

public class PermisoDecisionDTO {

    // id del supervisor que aprueba / rechaza
    private Long supervisorId;

    // motivo opcional para rechazo (o comentario)
    private String motivo;

    public Long getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(Long supervisorId) {
        this.supervisorId = supervisorId;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}

