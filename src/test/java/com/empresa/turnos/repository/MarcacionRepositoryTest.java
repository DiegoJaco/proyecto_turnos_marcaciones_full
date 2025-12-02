package com.empresa.turnos.repository;

import com.empresa.turnos.entity.Colaborador;
import com.empresa.turnos.entity.Marcacion;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class MarcacionRepositoryTest {

    @Autowired
    private MarcacionRepository marcacionRepository;

    @Autowired
    private ColaboradorRepository colaboradorRepository;

    @Test
    void guardarYConsultarMarcaciones() {
        // 1) Creamos un colaborador válido
        Colaborador col = new Colaborador();
        col.setDocumento("99999999");
        col.setNombres("Colab");
        col.setApellidos("Prueba");
        col.setRol(Colaborador.Rol.COLABORADOR);
        col.setActivo(true);
        col.setFechaIngreso(LocalDate.now());
        col.setPassword("123456"); 

        Colaborador colGuardado = colaboradorRepository.save(col);

        // 2) Creamos una marcación asociada a ese colaborador
        Marcacion m = new Marcacion();
        m.setColaborador(colGuardado);
        m.setFechaHora(LocalDateTime.now());
        m.setTipo(Marcacion.Tipo.INGRESO);
        m.setOrigen("WEB");

        Marcacion guardada = marcacionRepository.save(m);

        // 3) Definimos un rango alrededor de la fecha/hora insertada
        LocalDateTime desde = guardada.getFechaHora().minusMinutes(5);
        LocalDateTime hasta = guardada.getFechaHora().plusMinutes(5);

        // 4) Consultamos usando el método del repositorio
        List<Marcacion> resultados =
                marcacionRepository.findByFechaHoraBetweenOrderByFechaHora(desde, hasta);

        // 5) Verificaciones
        assertThat(resultados).isNotEmpty();

        Marcacion primera = resultados.get(0);
        assertThat(primera.getColaborador()).isNotNull();
        assertThat(primera.getColaborador().getId()).isEqualTo(colGuardado.getId());
        assertThat(primera.getTipo()).isEqualTo(Marcacion.Tipo.INGRESO);
        assertThat(primera.getOrigen()).isEqualTo("WEB");
    }
}

