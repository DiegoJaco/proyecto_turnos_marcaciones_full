package com.empresa.turnos.service;

import com.empresa.turnos.dto.PermisoRequestDTO;
import com.empresa.turnos.entity.Permiso;

import java.util.List;

public interface PermisoService {

    Permiso crear(PermisoRequestDTO dto);

    List<Permiso> listarPorColaborador(Long colaboradorId);

    List<Permiso> listarPorEstado(Permiso.Estado estado);

    List<Permiso> listarTodos();

    Permiso aprobar(Long idPermiso, Long supervisorId);

    Permiso rechazar(Long idPermiso, Long supervisorId, String motivo);
}


