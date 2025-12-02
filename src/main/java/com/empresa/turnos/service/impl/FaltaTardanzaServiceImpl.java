package com.empresa.turnos.service.impl;

import com.empresa.turnos.entity.FaltaTardanza;
import com.empresa.turnos.exception.NotFoundException;
import com.empresa.turnos.repository.FaltaTardanzaRepository;
import com.empresa.turnos.service.FaltaTardanzaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class FaltaTardanzaServiceImpl implements FaltaTardanzaService {

    private final FaltaTardanzaRepository faltaTardanzaRepository;

    public FaltaTardanzaServiceImpl(FaltaTardanzaRepository faltaTardanzaRepository) {
        this.faltaTardanzaRepository = faltaTardanzaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<FaltaTardanza> listar(FaltaTardanza.Tipo tipo, LocalDate fecha) {
        if (tipo != null && fecha != null) {
            return faltaTardanzaRepository.findByTipoAndFechaOrderByFechaDesc(tipo, fecha);
        } else if (tipo != null) {
            return faltaTardanzaRepository.findByTipoOrderByFechaDesc(tipo);
        } else if (fecha != null) {
            return faltaTardanzaRepository.findByFechaOrderByFechaDesc(fecha);
        } else {
            return faltaTardanzaRepository.findAllByOrderByFechaDesc();
        }
    }

    @Override
    public FaltaTardanza actualizarObservacion(Long id, String observacion) {
        FaltaTardanza ft = faltaTardanzaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Registro de falta/tardanza no encontrado"));

        ft.setObservacion(observacion);
        return faltaTardanzaRepository.save(ft);
    }
}



