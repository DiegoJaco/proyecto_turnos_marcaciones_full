package com.empresa.turnos.service;

import com.empresa.turnos.entity.FaltaTardanza;

import java.time.LocalDate;
import java.util.List;

public interface FaltaTardanzaService {

    List<FaltaTardanza> listar(FaltaTardanza.Tipo tipo, LocalDate fecha);

    FaltaTardanza actualizarObservacion(Long id, String observacion);
}


