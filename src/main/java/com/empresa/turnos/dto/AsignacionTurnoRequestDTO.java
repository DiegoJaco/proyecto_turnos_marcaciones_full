package com.empresa.turnos.dto;

import java.util.List;

public class AsignacionTurnoRequestDTO {

    private Long colaboradorId;
    private Long turnoId;
    /**
     * Días de la semana:
     * 1 = Lun, 2 = Mar, 3 = Mié, 4 = Jue, 5 = Vie, 6 = Sáb, 7 = Dom
     */
    private List<Integer> diasSemana;

    public Long getColaboradorId() {
        return colaboradorId;
    }

    public void setColaboradorId(Long colaboradorId) {
        this.colaboradorId = colaboradorId;
    }

    public Long getTurnoId() {
        return turnoId;
    }

    public void setTurnoId(Long turnoId) {
        this.turnoId = turnoId;
    }

    public List<Integer> getDiasSemana() {
        return diasSemana;
    }

    public void setDiasSemana(List<Integer> diasSemana) {
        this.diasSemana = diasSemana;
    }
}

