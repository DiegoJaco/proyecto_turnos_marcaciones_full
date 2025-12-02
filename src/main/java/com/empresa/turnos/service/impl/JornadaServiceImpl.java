package com.empresa.turnos.service.impl;

import com.empresa.turnos.entity.Colaborador;
import com.empresa.turnos.entity.Horario;
import com.empresa.turnos.entity.Jornada;
import com.empresa.turnos.entity.Marcacion;
import com.empresa.turnos.entity.Turno;
import com.empresa.turnos.entity.FaltaTardanza;
import com.empresa.turnos.exception.NotFoundException;
import com.empresa.turnos.repository.ColaboradorRepository;
import com.empresa.turnos.repository.HorarioRepository;
import com.empresa.turnos.repository.JornadaRepository;
import com.empresa.turnos.repository.MarcacionRepository;
import com.empresa.turnos.repository.FaltaTardanzaRepository;
import com.empresa.turnos.service.HoraExtraService;
import com.empresa.turnos.service.JornadaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class JornadaServiceImpl implements JornadaService {

    private final JornadaRepository jornadaRepository;
    private final MarcacionRepository marcacionRepository;
    private final ColaboradorRepository colaboradorRepository;
    private final HorarioRepository horarioRepository;
    private final HoraExtraService horaExtraService;
    private final FaltaTardanzaRepository faltaTardanzaRepository;   // 👈 NUEVO

    public JornadaServiceImpl(JornadaRepository jornadaRepository,
                              MarcacionRepository marcacionRepository,
                              ColaboradorRepository colaboradorRepository,
                              HorarioRepository horarioRepository,
                              HoraExtraService horaExtraService,
                              FaltaTardanzaRepository faltaTardanzaRepository) {   // 👈 NUEVO
        this.jornadaRepository = jornadaRepository;
        this.marcacionRepository = marcacionRepository;
        this.colaboradorRepository = colaboradorRepository;
        this.horarioRepository = horarioRepository;
        this.horaExtraService = horaExtraService;
        this.faltaTardanzaRepository = faltaTardanzaRepository;      // 👈 NUEVO
    }

    @Override
    public void generarJornada(Long colaboradorId, LocalDate fecha) {
        Colaborador col = colaboradorRepository.findById(colaboradorId)
                .orElseThrow(() -> new NotFoundException("Colaborador no encontrado"));

        LocalDateTime inicioDia = fecha.atStartOfDay();
        LocalDateTime finDia = fecha.plusDays(1).atStartOfDay().minusSeconds(1);

        List<Marcacion> marcacionesDia =
                marcacionRepository.findByColaborador_IdAndFechaHoraBetweenOrderByFechaHoraAsc(
                        colaboradorId, inicioDia, finDia);

        // Si no hay marcaciones, aquí no generamos jornada;
        // las FALTAS se manejan en generarFaltasDelDia()
        if (marcacionesDia.isEmpty()) {
            return;
        }

        // Primer ingreso
        Marcacion ingreso = marcacionesDia.stream()
                .filter(m -> m.getTipo() == Marcacion.Tipo.INGRESO)
                .findFirst()
                .orElse(null);

        // Última salida
        Marcacion salida = marcacionesDia.stream()
                .filter(m -> m.getTipo() == Marcacion.Tipo.SALIDA)
                .reduce((first, second) -> second)
                .orElse(null);

        String diaSemana = fecha.getDayOfWeek().name();

        Horario horario = horarioRepository
                .findByColaborador_IdAndDiaSemana(colaboradorId, diaSemana)
                .orElse(null);

        Turno turno = horario != null ? horario.getTurno() : null;

        Jornada jornada = jornadaRepository
                .findByColaborador_IdAndFecha(colaboradorId, fecha)
                .orElseGet(() -> {
                    Jornada j = new Jornada();
                    j.setColaborador(col);
                    j.setFecha(fecha);
                    return j;
                });

        if (ingreso != null) {
            jornada.setHoraEntrada(ingreso.getFechaHora().toLocalTime());
        }
        if (salida != null) {
            jornada.setHoraSalida(salida.getFechaHora().toLocalTime());
        }

        jornada.setTurno(turno);

        int minutosTardanza = 0;
        int minutosExtra = 0;

        /* =====================
         *   TARDANZAS (>10min)
         * ===================== */
        if (turno != null && ingreso != null) {
            LocalTime horaTeorica = turno.getHoraInicio();
            LocalTime horaReal = ingreso.getFechaHora().toLocalTime();

            long diffMin = Duration.between(horaTeorica, horaReal).toMinutes();

            // Regla: sólo cuenta como tardanza si pasa los 10 minutos
            if (diffMin > 10) {
                minutosTardanza = (int) diffMin;   // guardamos el total de minutos tarde
            }
        }

        /* =====================
         *     HORAS EXTRA
         * ===================== */
        if (turno != null && salida != null) {
            LocalDateTime horaFinTeorica = LocalDateTime.of(fecha, turno.getHoraFin());
            LocalDateTime horaSalidaReal = salida.getFechaHora();

            long diffExtra = Duration.between(horaFinTeorica, horaSalidaReal).toMinutes();
            if (diffExtra > 0) {
                minutosExtra = (int) diffExtra;
            }
        }

        jornada.setMinutosTardanza(minutosTardanza);
        jornada.setMinutosExtra(minutosExtra);

        // Si hay más de 15 minutos extra, registrar en HORA_EXTRA
        if (minutosExtra > 15) {
            horaExtraService.detectarOAumentar(colaboradorId, fecha, minutosExtra);
        }

        // Estado COMPLETADA / INCOMPLETA
        String estado;
        if (ingreso == null || salida == null) {
            estado = "INCOMPLETA";
        } else {
            estado = "COMPLETADA";
        }
        jornada.setEstado(estado);

        jornadaRepository.save(jornada);

        /* ==================================
         *   REGISTRO EN FALTA_TARDANZA
         * ================================== */

        // 1) TARDANZA
        if (minutosTardanza > 10) {
            boolean yaExiste = faltaTardanzaRepository
                    .existsByColaborador_IdAndFechaAndTipo(
                            colaboradorId, fecha, FaltaTardanza.Tipo.TARDANZA
                    );
            if (!yaExiste) {
                FaltaTardanza ft = new FaltaTardanza();
                ft.setColaborador(col);
                ft.setFecha(fecha);
                ft.setTipo(FaltaTardanza.Tipo.TARDANZA);
                ft.setMinutos(minutosTardanza);
                ft.setObservacion("Ingreso tardío (" + minutosTardanza + " minutos)");
                faltaTardanzaRepository.save(ft);
            }
        }
        // Las FALTAS se insertan en generarFaltasDelDia()
    }

    @Override
    public void cerrarSiCorresponde(Long colaboradorId, LocalDate fecha) {
        generarJornada(colaboradorId, fecha);
    }

    @Override
    public void generarFaltasDelDia(LocalDate fecha) {
        List<Colaborador> colaboradores = colaboradorRepository.findAll();

        LocalDateTime desde = fecha.atStartOfDay();
        LocalDateTime hasta = fecha.plusDays(1).atStartOfDay().minusSeconds(1);

        for (Colaborador c : colaboradores) {
            if (c.getActivo() != null && !c.getActivo()) {
                continue;
            }

            Long colabId = c.getId();

            // Ya hay jornada → no es falta
            if (jornadaRepository.existsByColaborador_IdAndFecha(colabId, fecha)) {
                continue;
            }

            boolean tieneMarcaciones = marcacionRepository
                    .existsByColaborador_IdAndFechaHoraBetween(colabId, desde, hasta);

            if (tieneMarcaciones) {
                // tendrá su jornada calculada por generarJornada()
                continue;
            }

            // ======== JORNADA CON FALTA ========
            Jornada j = new Jornada();
            j.setColaborador(c);
            j.setFecha(fecha);
            j.setTurno(null);
            j.setHoraEntrada(null);
            j.setHoraSalida(null);
            j.setMinutosTardanza(0);
            j.setMinutosExtra(0);
            j.setEstado("FALTA");
            jornadaRepository.save(j);

            // ======== REGISTRO EN FALTA_TARDANZA ========
            boolean yaExisteFalta = faltaTardanzaRepository
                    .existsByColaborador_IdAndFechaAndTipo(
                            colabId, fecha, FaltaTardanza.Tipo.FALTA
                    );
            if (!yaExisteFalta) {
                FaltaTardanza ft = new FaltaTardanza();
                ft.setColaborador(c);
                ft.setFecha(fecha);
                ft.setTipo(FaltaTardanza.Tipo.FALTA);
                ft.setMinutos(0);
                ft.setObservacion("No marcó ingreso (falta)");
                faltaTardanzaRepository.save(ft);
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<Jornada> listarPorColaboradorYFechas(Long colaboradorId,
                                                     LocalDate desde,
                                                     LocalDate hasta) {
        if (desde == null && hasta == null) {
            return jornadaRepository.findByColaborador_IdOrderByFechaDesc(colaboradorId);
        }

        LocalDate fDesde = (desde != null) ? desde : LocalDate.of(1970, 1, 1);
        LocalDate fHasta = (hasta != null) ? hasta : LocalDate.of(2999, 12, 31);

        return jornadaRepository
                .findByColaborador_IdAndFechaBetweenOrderByFechaDesc(colaboradorId, fDesde, fHasta);
    }
}









