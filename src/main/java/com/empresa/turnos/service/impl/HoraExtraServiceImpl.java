package com.empresa.turnos.service.impl;

import com.empresa.turnos.entity.Colaborador;
import com.empresa.turnos.entity.HoraExtra;
import com.empresa.turnos.exception.NotFoundException;
import com.empresa.turnos.repository.ColaboradorRepository;
import com.empresa.turnos.repository.HoraExtraRepository;
import com.empresa.turnos.service.HoraExtraService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class HoraExtraServiceImpl implements HoraExtraService {

    private final HoraExtraRepository horaExtraRepository;
    private final ColaboradorRepository colaboradorRepository;

    public HoraExtraServiceImpl(HoraExtraRepository horaExtraRepository,
                                ColaboradorRepository colaboradorRepository) {
        this.horaExtraRepository = horaExtraRepository;
        this.colaboradorRepository = colaboradorRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<HoraExtra> listar(HoraExtra.Estado estado, LocalDate fecha) {
        if (estado != null && fecha != null) {
            return horaExtraRepository.findByEstadoAndFecha(estado, fecha);
        } else if (estado != null) {
            return horaExtraRepository.findByEstado(estado);
        } else if (fecha != null) {
            return horaExtraRepository.findByFecha(fecha);
        } else {
            return horaExtraRepository.findAll();
        }
    }

    @Override
    public HoraExtra aprobar(Long id, int minutosAprobados, String motivo, Long supervisorId) {
        HoraExtra he = horaExtraRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Hora extra no encontrada"));

        // ⬅️ AQUÍ ESTABA EL ERROR: no compares con null si es int
        if (minutosAprobados <= 0) {
            minutosAprobados = he.getMinutosDetectados();
        }

        he.setMinutosAprobados(minutosAprobados);
        he.setEstado(HoraExtra.Estado.APROBADO);

        if (motivo != null && !motivo.isBlank()) {
            he.setMotivo(motivo);
        }

        he.setAprobadoPor(supervisorId);      // campo Long en la entidad
        he.setFechaDecision(LocalDateTime.now());

        return horaExtraRepository.save(he);
    }

    @Override
    public HoraExtra rechazar(Long id, String motivo, Long supervisorId) {
        HoraExtra he = horaExtraRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Hora extra no encontrada"));

        he.setEstado(HoraExtra.Estado.RECHAZADO);
        he.setMinutosAprobados(0);

        if (motivo != null && !motivo.isBlank()) {
            he.setMotivo(motivo);
        }

        he.setAprobadoPor(supervisorId);
        he.setFechaDecision(LocalDateTime.now());

        return horaExtraRepository.save(he);
    }

    @Override
    public void detectarOAumentar(Long colaboradorId, LocalDate fecha, int minutosDetectados) {
        if (minutosDetectados <= 0) {
            return;
        }

        // ¿ya existe un registro PENDIENTE para ese colaborador y fecha?
        HoraExtra existente = horaExtraRepository
                .findByColaborador_IdAndFechaAndEstado(
                        colaboradorId, fecha, HoraExtra.Estado.PENDIENTE
                )
                .orElse(null);

        if (existente != null) {
            int actual = existente.getMinutosDetectados();
            existente.setMinutosDetectados(actual + minutosDetectados);
            horaExtraRepository.save(existente);
            return;
        }

        // Crear nuevo registro
        Colaborador col = colaboradorRepository.findById(colaboradorId)
                .orElseThrow(() -> new NotFoundException("Colaborador no encontrado"));

        HoraExtra he = new HoraExtra();
        he.setColaborador(col);
        he.setFecha(fecha);
        he.setMinutosDetectados(minutosDetectados);
        he.setMinutosAprobados(0);
        he.setEstado(HoraExtra.Estado.PENDIENTE);
        he.setAprobadoPor(null);
        he.setFechaDecision(null);
        he.setMotivo(null);

        horaExtraRepository.save(he);
    }
}





