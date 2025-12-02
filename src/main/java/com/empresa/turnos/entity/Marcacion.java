package com.empresa.turnos.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
    public class Marcacion {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @ManyToOne
        @JoinColumn(name = "colaborador_id")
        @JsonIgnoreProperties({"marcaciones", "horarios", "jornadas"})  // ← evita recursión
        private Colaborador colaborador;

        private LocalDateTime fechaHora;
        private String origen;

        @Enumerated(EnumType.STRING)
        private Tipo tipo;

        @ManyToOne
        @JoinColumn(name = "jornada_id", nullable = true)
        @JsonIgnoreProperties({"marcaciones"})
        private Jornada jornada;

        public enum Tipo {
            INGRESO, INICIO_REFRIGERIO, FIN_REFRIGERIO, SALIDA
        }

    // getters y setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Colaborador getColaborador() { return colaborador; }
    public void setColaborador(Colaborador colaborador) { this.colaborador = colaborador; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public String getOrigen() { return origen; }
    public void setOrigen(String origen) { this.origen = origen; }

    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }

    public Jornada getJornada() { return jornada; }
    public void setJornada(Jornada jornada) { this.jornada = jornada; }
}


