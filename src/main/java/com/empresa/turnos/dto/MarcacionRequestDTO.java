package com.empresa.turnos.dto;

import com.empresa.turnos.entity.Marcacion;
import jakarta.validation.constraints.NotNull;

public class MarcacionRequestDTO {

    @NotNull
    private Long colaboradorId;

    @NotNull
    private Marcacion.Tipo tipo;

    public Long getColaboradorId() {
        return colaboradorId;
    }

    public void setColaboradorId(Long colaboradorId) {
        this.colaboradorId = colaboradorId;
    }

    public Marcacion.Tipo getTipo() {
        return tipo;
    }

    public void setTipo(Marcacion.Tipo tipo) {
        this.tipo = tipo;
    }
}

