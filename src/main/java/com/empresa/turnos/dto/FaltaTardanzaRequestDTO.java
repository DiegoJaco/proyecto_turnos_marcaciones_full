package com.empresa.turnos.dto;

import com.empresa.turnos.entity.FaltaTardanza;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public class FaltaTardanzaRequestDTO {

    @NotNull
    private FaltaTardanza.Tipo tipo;

    @NotNull
    private Long colaboradorId;

    @NotNull
    private LocalDate fecha;

    private Integer minutos;

    private String observacion;

    public FaltaTardanzaRequestDTO() {
    }

    public FaltaTardanza.Tipo getTipo() {
        return tipo;
    }

    public void setTipo(FaltaTardanza.Tipo tipo) {
        this.tipo = tipo;
    }

    public Long getColaboradorId() {
        return colaboradorId;
    }

    public void setColaboradorId(Long colaboradorId) {
        this.colaboradorId = colaboradorId;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public Integer getMinutos() {
        return minutos;
    }

    public void setMinutos(Integer minutos) {
        this.minutos = minutos;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }
}


