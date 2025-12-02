package com.empresa.turnos.service.impl;

import com.empresa.turnos.entity.Colaborador;
import com.empresa.turnos.entity.Marcacion;
import com.empresa.turnos.exception.NotFoundException;
import com.empresa.turnos.repository.ColaboradorRepository;
import com.empresa.turnos.repository.MarcacionRepository;
import com.empresa.turnos.service.JornadaService;
import com.empresa.turnos.service.MarcacionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class MarcacionServiceImpl implements MarcacionService {

    private final MarcacionRepository marcacionRepository;
    private final ColaboradorRepository colaboradorRepository;
    private final JornadaService jornadaService;

    public MarcacionServiceImpl(MarcacionRepository marcacionRepository,
                                ColaboradorRepository colaboradorRepository,
                                JornadaService jornadaService) {
        this.marcacionRepository = marcacionRepository;
        this.colaboradorRepository = colaboradorRepository;
        this.jornadaService = jornadaService;
    }

    @Override
    public Marcacion registrar(Long colaboradorId, Marcacion.Tipo tipo) {
        Colaborador col = colaboradorRepository.findById(colaboradorId)
                .orElseThrow(() -> new NotFoundException("Colaborador no encontrado"));

        LocalDateTime ahora = LocalDateTime.now();
        LocalDate fecha = ahora.toLocalDate();

        LocalDateTime inicioDia = fecha.atStartOfDay();
        LocalDateTime finDia = fecha.plusDays(1).atStartOfDay().minusSeconds(1);

        // 1) No repetir el mismo tipo en el mismo día
        boolean yaExiste = marcacionRepository
                .existsByColaborador_IdAndTipoAndFechaHoraBetween(
                        colaboradorId, tipo, inicioDia, finDia
                );
        if (yaExiste) {
            throw new IllegalStateException(
                    "Ya existe una marcación de tipo " + tipo + " para hoy."
            );
        }

        // 2) Reglas especiales

        // FIN_REFRIGERIO: solo si han pasado al menos 55 minutos desde INICIO_REFRIGERIO
        if (tipo == Marcacion.Tipo.FIN_REFRIGERIO) {
            var inicioRefOpt = marcacionRepository
                    .findTopByColaborador_IdAndTipoOrderByFechaHoraDesc(
                            colaboradorId, Marcacion.Tipo.INICIO_REFRIGERIO);

            var inicioRef = inicioRefOpt.orElseThrow(
                    () -> new IllegalStateException(
                            "No hay INICIO_REFRIGERIO registrado para hoy."
                    )
            );

            long minutos = Duration.between(inicioRef.getFechaHora(), ahora).toMinutes();
            if (minutos < 55) {
                throw new IllegalStateException(
                        "Debe transcurrir al menos 55 minutos entre INICIO y FIN de refrigerio."
                );
            }
        }

        // SALIDA: solo si han pasado 8 horas desde INGRESO
        if (tipo == Marcacion.Tipo.SALIDA) {
            var ingresoOpt = marcacionRepository
                    .findTopByColaborador_IdAndTipoAndFechaHoraBetweenOrderByFechaHoraAsc(
                            colaboradorId,
                            Marcacion.Tipo.INGRESO,
                            inicioDia,
                            finDia
                    );

            var ingreso = ingresoOpt.orElseThrow(
                    () -> new IllegalStateException(
                            "No hay marcación de INGRESO para hoy."
                    )
            );

            long minutos = Duration.between(ingreso.getFechaHora(), ahora).toMinutes();
            if (minutos < 8 * 60) {
                throw new IllegalStateException(
                        "La SALIDA sólo puede marcarse luego de 8 horas desde el INGRESO."
                );
            }
        }

        // 3) Registrar marcación
        Marcacion m = new Marcacion();
        m.setColaborador(col);
        m.setFechaHora(ahora);
        m.setTipo(tipo);
        m.setOrigen("WEB");

        Marcacion guardada = marcacionRepository.save(m);

        // 4) Al marcar SALIDA generamos/actualizamos la jornada del día
        if (tipo == Marcacion.Tipo.SALIDA) {
            jornadaService.generarJornada(colaboradorId, fecha);
        }

        return guardada;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Marcacion> ultimasPorColaborador(Long colaboradorId) {
        return marcacionRepository
                .findTop10ByColaborador_IdOrderByFechaHoraDesc(colaboradorId);
    }

    // 🔹 NUEVO: usado por el supervisor para filtrar marcaciones
    @Override
    @Transactional(readOnly = true)
    public List<Marcacion> buscarPorFiltros(Long colaboradorId, LocalDate fecha) {
        LocalDate f = (fecha != null) ? fecha : LocalDate.now();

        LocalDateTime desde = f.atStartOfDay();
        LocalDateTime hasta = f.plusDays(1).atStartOfDay().minusSeconds(1);

        if (colaboradorId != null) {
            return marcacionRepository
                    .findByColaborador_IdAndFechaHoraBetweenOrderByFechaHoraAsc(
                            colaboradorId, desde, hasta
                    );
        } else {
            return marcacionRepository
                    .findByFechaHoraBetweenOrderByFechaHoraAsc(desde, hasta);
        }
    }
}