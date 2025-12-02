package com.empresa.turnos.service.impl;

import com.empresa.turnos.dto.PermisoRequestDTO;
import com.empresa.turnos.entity.Colaborador;
import com.empresa.turnos.entity.Permiso;
import com.empresa.turnos.exception.BusinessException;
import com.empresa.turnos.exception.NotFoundException;
import com.empresa.turnos.repository.ColaboradorRepository;
import com.empresa.turnos.repository.PermisoRepository;
import com.empresa.turnos.service.PermisoService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class PermisoServiceImpl implements PermisoService {

    private final PermisoRepository permisoRepository;
    private final ColaboradorRepository colaboradorRepository;

    public PermisoServiceImpl(PermisoRepository permisoRepository,
                              ColaboradorRepository colaboradorRepository) {
        this.permisoRepository = permisoRepository;
        this.colaboradorRepository = colaboradorRepository;
    }

    @Override
    public Permiso crear(PermisoRequestDTO dto) {
        Colaborador col = colaboradorRepository.findById(dto.getColaboradorId())
                .orElseThrow(() -> new NotFoundException("Colaborador no encontrado"));

        // Validaciones básicas de fechas
        if (dto.getFechaInicio() == null || dto.getFechaFin() == null) {
            throw new BusinessException("Debe indicar fecha de inicio y fin del permiso.");
        }

        if (dto.getFechaFin().isBefore(dto.getFechaInicio())) {
            throw new BusinessException("La fecha fin no puede ser anterior a la fecha inicio.");
        }

        // REGLA: no permitir cruces de días de permiso para el mismo colaborador
        boolean existeCruce = permisoRepository.existeCruceFechas(
                col.getId(),
                dto.getFechaInicio(),
                dto.getFechaFin(),
                Permiso.Estado.RECHAZADO // ignoramos los permisos rechazados
        );

        if (existeCruce) {
            throw new BusinessException(
                    "El colaborador ya tiene un permiso que se cruza con el rango de fechas indicado."
            );
        }

        Permiso p = new Permiso();
        p.setColaborador(col);

        // dto.getTipo() viene como String (VACACIONES, LICENCIA, etc.)
        if (dto.getTipo() != null) {
            Permiso.Tipo tipo = Permiso.Tipo.valueOf(dto.getTipo().toUpperCase());
            p.setTipo(tipo);
        }

        p.setFechaInicio(dto.getFechaInicio());
        p.setFechaFin(dto.getFechaFin());
        p.setMotivo(dto.getMotivo());

        // siempre inicia como PENDIENTE
        p.setEstado(Permiso.Estado.PENDIENTE);
        p.setAprobadoPor(null);
        p.setFechaDecision(null);

        return permisoRepository.save(p);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Permiso> listarPorColaborador(Long colaboradorId) {
        return permisoRepository.findByColaborador_IdOrderByFechaInicioDesc(colaboradorId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Permiso> listarPorEstado(Permiso.Estado estado) {
        return permisoRepository.findByEstadoOrderByFechaInicioDesc(estado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Permiso> listarTodos() {
        return permisoRepository.findAllByOrderByFechaInicioDesc();
    }

    @Override
    public Permiso aprobar(Long idPermiso, Long supervisorId) {
        Permiso p = permisoRepository.findById(idPermiso)
                .orElseThrow(() -> new NotFoundException("Permiso no encontrado"));

        p.setEstado(Permiso.Estado.APROBADO);
        p.setAprobadoPor(supervisorId);
        p.setFechaDecision(LocalDateTime.now());
        return permisoRepository.save(p);
    }

    @Override
    public Permiso rechazar(Long idPermiso, Long supervisorId, String motivo) {
        Permiso p = permisoRepository.findById(idPermiso)
                .orElseThrow(() -> new NotFoundException("Permiso no encontrado"));

        p.setEstado(Permiso.Estado.RECHAZADO);
        p.setAprobadoPor(supervisorId);
        p.setFechaDecision(LocalDateTime.now());

        if (motivo != null && !motivo.isBlank()) {
            // puedes usar este mismo campo motivo como motivo de rechazo
            p.setMotivo(motivo);
        }

        return permisoRepository.save(p);
    }
}