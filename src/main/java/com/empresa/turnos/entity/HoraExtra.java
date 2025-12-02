package com.empresa.turnos.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "hora_extra")
public class HoraExtra {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "colaborador_id", nullable = false)
    private Colaborador colaborador;

    private LocalDate fecha;
    private int minutosDetectados;
    private int minutosAprobados;

    @Enumerated(EnumType.STRING)
    private Estado estado;

    private Long aprobadoPor;
    private LocalDateTime fechaDecision;
    private String motivo;

    public enum Estado {
        PENDIENTE,
        APROBADO,
        RECHAZADO
    }


    public HoraExtra() {
    }

    public Long getId() {
        return id;
    }

    public Colaborador getColaborador() {
        return colaborador;
    }

    public void setColaborador(Colaborador colaborador) {
        this.colaborador = colaborador;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public int getMinutosDetectados() {
        return minutosDetectados;
    }

    public void setMinutosDetectados(int minutosDetectados) {
        this.minutosDetectados = minutosDetectados;
    }

    public Integer getMinutosAprobados() {
        return minutosAprobados;
    }

    public void setMinutosAprobados(Integer minutosAprobados) {
        this.minutosAprobados = minutosAprobados;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public Long getAprobadoPor() {
        return aprobadoPor;
    }
    
    public void setAprobadoPor(Long aprobadoPor) {
        this.aprobadoPor = aprobadoPor;
    }

    public LocalDateTime getFechaDecision() {
        return fechaDecision;
    }

    public void setFechaDecision(LocalDateTime fechaDecision) {
        this.fechaDecision = fechaDecision;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}




