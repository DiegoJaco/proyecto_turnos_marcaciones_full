package com.empresa.turnos.service;

import com.empresa.turnos.dto.PermisoRequestDTO;
import com.empresa.turnos.entity.Colaborador;
import com.empresa.turnos.entity.Permiso;
import com.empresa.turnos.exception.BusinessException;
import com.empresa.turnos.exception.NotFoundException;
import com.empresa.turnos.repository.ColaboradorRepository;
import com.empresa.turnos.repository.PermisoRepository;
import com.empresa.turnos.service.impl.PermisoServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PermisoServiceTest {

    @Mock
    private PermisoRepository permisoRepository;
    @Mock
    private ColaboradorRepository colaboradorRepository;

    @InjectMocks
    private PermisoServiceImpl permisoService;

    // Helpers

    private Colaborador buildColaborador() {
        Colaborador c = new Colaborador();
        c.setId(1L);
        c.setNombres("Diego");
        c.setApellidos("Jacobo");
        c.setDocumento("12345678");
        c.setPassword("123456");
        c.setActivo(true);
        c.setFechaIngreso(LocalDate.now());
        c.setRol(Colaborador.Rol.COLABORADOR);
        return c;
    }

    private PermisoRequestDTO buildDto(LocalDate inicio, LocalDate fin) {
        PermisoRequestDTO dto = new PermisoRequestDTO();
        dto.setColaboradorId(1L);
        dto.setTipo("VACACIONES");
        dto.setFechaInicio(inicio);
        dto.setFechaFin(fin);
        dto.setMotivo("Vacaciones de prueba");
        return dto;
    }

    @Test
    @DisplayName("Crear permiso sin traslape OK")
    void crearPermiso_sinTraslape_ok() {
        LocalDate ini = LocalDate.of(2025, 1, 10);
        LocalDate fin = LocalDate.of(2025, 1, 15);

        when(colaboradorRepository.findById(1L))
                .thenReturn(Optional.of(buildColaborador()));

        // No hay cruce de fechas
        when(permisoRepository.existeCruceFechas(
                eq(1L), eq(ini), eq(fin), eq(Permiso.Estado.RECHAZADO)))
                .thenReturn(false);

        // Devolvemos el mismo objeto que se guarda
        when(permisoRepository.save(any(Permiso.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        Permiso result = permisoService.crear(buildDto(ini, fin));

        assertEquals(Permiso.Tipo.VACACIONES, result.getTipo());
        assertEquals(Permiso.Estado.PENDIENTE, result.getEstado());
        assertEquals(ini, result.getFechaInicio());
        assertEquals(fin, result.getFechaFin());
        verify(permisoRepository).save(any(Permiso.class));
    }

    @Test
    @DisplayName("No permite traslape de fechas para el mismo colaborador")
    void crearPermiso_conTraslape_lanzaError() {
        LocalDate ini = LocalDate.of(2025, 1, 10);
        LocalDate fin = LocalDate.of(2025, 1, 15);

        when(colaboradorRepository.findById(1L))
                .thenReturn(Optional.of(buildColaborador()));

        // Sí hay cruce de fechas
        when(permisoRepository.existeCruceFechas(
                eq(1L), eq(ini), eq(fin), eq(Permiso.Estado.RECHAZADO)))
                .thenReturn(true);

        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> permisoService.crear(buildDto(ini, fin))
        );

        String msg = ex.getMessage().toLowerCase();
        assertTrue(msg.contains("cruza") || msg.contains("solapa") || msg.contains("traslape"));

        verify(permisoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Lanza NotFoundException si el colaborador no existe")
    void crearPermiso_colaboradorNoExiste() {
        when(colaboradorRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> permisoService.crear(buildDto(
                        LocalDate.now(),
                        LocalDate.now().plusDays(1))));
    }
}