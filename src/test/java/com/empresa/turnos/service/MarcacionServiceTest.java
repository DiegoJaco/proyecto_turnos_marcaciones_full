package com.empresa.turnos.service;

import com.empresa.turnos.entity.Colaborador;
import com.empresa.turnos.entity.Marcacion;
import com.empresa.turnos.exception.NotFoundException;
import com.empresa.turnos.repository.ColaboradorRepository;
import com.empresa.turnos.repository.MarcacionRepository;
import com.empresa.turnos.service.impl.MarcacionServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MarcacionServiceTest {

    @Mock
    private MarcacionRepository marcacionRepository;
    @Mock
    private ColaboradorRepository colaboradorRepository;
    @Mock
    private JornadaService jornadaService;

    @InjectMocks
    private MarcacionServiceImpl marcacionService;

    private Colaborador buildColaborador() {
        Colaborador c = new Colaborador();
        c.setId(1L);
        c.setNombres("Diego");
        c.setApellidos("Jacobo");
        c.setDocumento("12345678");
        c.setPassword("123456");
        c.setFechaIngreso(LocalDate.now());
        c.setActivo(true);
        c.setRol(Colaborador.Rol.COLABORADOR);
        return c;
    }

    @Test
    @DisplayName("Registrar marcación INGRESO OK")
    void registrarIngreso_ok() {
        Colaborador col = buildColaborador();

        when(colaboradorRepository.findById(1L)).thenReturn(Optional.of(col));
        when(marcacionRepository.existsByColaborador_IdAndTipoAndFechaHoraBetween(
                anyLong(), any(), any(), any())
        ).thenReturn(false);
        when(marcacionRepository.save(any(Marcacion.class)))
                .thenAnswer(inv -> {
                    Marcacion m = inv.getArgument(0);
                    m.setId(10L);
                    return m;
                });

        Marcacion result = marcacionService.registrar(1L, Marcacion.Tipo.INGRESO);

        assertNotNull(result.getId());
        assertEquals(Marcacion.Tipo.INGRESO, result.getTipo());
        verify(marcacionRepository).save(any(Marcacion.class));
    }

    @Test
    @DisplayName("No permite repetir mismo tipo de marcación en el día")
    void noPermiteDuplicarTipoEnElDia() {
        Colaborador col = buildColaborador();
        when(colaboradorRepository.findById(1L)).thenReturn(Optional.of(col));
        when(marcacionRepository.existsByColaborador_IdAndTipoAndFechaHoraBetween(
                anyLong(), any(), any(), any())
        ).thenReturn(true);

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> marcacionService.registrar(1L, Marcacion.Tipo.INGRESO)
        );

        assertTrue(ex.getMessage().contains("Ya existe una marcación de tipo INGRESO"));
        verify(marcacionRepository, never()).save(any());
    }

    @Test
    @DisplayName("FIN_REFRIGERIO solo después de 55 minutos desde INICIO_REFRIGERIO")
    void finRefrigerio_requiere55Minutos() {
        Colaborador col = buildColaborador();
        when(colaboradorRepository.findById(1L)).thenReturn(Optional.of(col));
        when(marcacionRepository.existsByColaborador_IdAndTipoAndFechaHoraBetween(
                anyLong(), eq(Marcacion.Tipo.FIN_REFRIGERIO), any(), any())
        ).thenReturn(false);
        Marcacion inicioRefCorto = new Marcacion();
        inicioRefCorto.setFechaHora(LocalDateTime.now().minusMinutes(10));
        when(marcacionRepository.findTopByColaborador_IdAndTipoOrderByFechaHoraDesc(
                anyLong(), eq(Marcacion.Tipo.INICIO_REFRIGERIO))
        ).thenReturn(Optional.of(inicioRefCorto));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> marcacionService.registrar(1L, Marcacion.Tipo.FIN_REFRIGERIO)
        );
        assertTrue(ex.getMessage().contains("55 minutos"));
        Marcacion inicioRefLargo = new Marcacion();
        inicioRefLargo.setFechaHora(LocalDateTime.now().minusMinutes(60));
        when(marcacionRepository.findTopByColaborador_IdAndTipoOrderByFechaHoraDesc(
                anyLong(), eq(Marcacion.Tipo.INICIO_REFRIGERIO))
        ).thenReturn(Optional.of(inicioRefLargo));
        when(marcacionRepository.save(any(Marcacion.class)))
                .thenAnswer(inv -> {
                    Marcacion m = inv.getArgument(0);
                    m.setId(20L);
                    return m;
                });

        Marcacion ok = marcacionService.registrar(1L, Marcacion.Tipo.FIN_REFRIGERIO);
        assertNotNull(ok.getId());
    }

    @Test
    @DisplayName("SALIDA solo después de 8 horas desde INGRESO")
    void salida_requiere8Horas() {
        Colaborador col = buildColaborador();
        when(colaboradorRepository.findById(1L)).thenReturn(Optional.of(col));
        when(marcacionRepository.existsByColaborador_IdAndTipoAndFechaHoraBetween(
                anyLong(), eq(Marcacion.Tipo.SALIDA), any(), any())
        ).thenReturn(false);
        Marcacion ingresoCorto = new Marcacion();
        ingresoCorto.setFechaHora(LocalDateTime.now().minusHours(4));
        when(marcacionRepository
                .findTopByColaborador_IdAndTipoAndFechaHoraBetweenOrderByFechaHoraAsc(
                        anyLong(), eq(Marcacion.Tipo.INGRESO), any(), any())
        ).thenReturn(Optional.of(ingresoCorto));

        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> marcacionService.registrar(1L, Marcacion.Tipo.SALIDA)
        );
        assertTrue(ex.getMessage().contains("8 horas"));
        Marcacion ingresoLargo = new Marcacion();
        ingresoLargo.setFechaHora(LocalDateTime.now().minusHours(9));
        when(marcacionRepository
                .findTopByColaborador_IdAndTipoAndFechaHoraBetweenOrderByFechaHoraAsc(
                        anyLong(), eq(Marcacion.Tipo.INGRESO), any(), any())
        ).thenReturn(Optional.of(ingresoLargo));
        when(marcacionRepository.save(any(Marcacion.class)))
                .thenAnswer(inv -> {
                    Marcacion m = inv.getArgument(0);
                    m.setId(30L);
                    return m;
                });

        Marcacion salida = marcacionService.registrar(1L, Marcacion.Tipo.SALIDA);
        assertNotNull(salida.getId());
    }

    @Test
    @DisplayName("Lanza NotFoundException si el colaborador no existe")
    void colaboradorNoExiste_lanzaNotFound() {
        when(colaboradorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> marcacionService.registrar(99L, Marcacion.Tipo.INGRESO));
    }
}