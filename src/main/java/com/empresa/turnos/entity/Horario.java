package com.empresa.turnos.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "horario")
public class Horario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "colaborador_id")
    private Colaborador colaborador;

    @ManyToOne(optional = false)
    @JoinColumn(name = "turno_id")
    private Turno turno;

    /**
     * Guardamos el día como cadena para cuadrar con tu tabla:
     * "1" = Lun, "2" = Mar, ..., "7" = Dom
     */
    @Column(name = "dia_semana", nullable = false, length = 10)
    private String diaSemana;

    public Long getId() {
        return id;
    }

    public Colaborador getColaborador() {
        return colaborador;
    }

    public void setColaborador(Colaborador colaborador) {
        this.colaborador = colaborador;
    }

    public Turno getTurno() {
        return turno;
    }

    public void setTurno(Turno turno) {
        this.turno = turno;
    }

    public String getDiaSemana() {
        return diaSemana;
    }

    public void setDiaSemana(String diaSemana) {
        this.diaSemana = diaSemana;
    }
}


