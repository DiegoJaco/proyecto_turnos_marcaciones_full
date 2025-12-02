package com.empresa.turnos.integration;

import com.empresa.turnos.Application;
import com.empresa.turnos.entity.*;
import com.empresa.turnos.repository.*;
import com.empresa.turnos.service.MarcacionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@SpringBootTest(
        classes = Application.class,
        properties = {
                "spring.datasource.url=jdbc:h2:mem:turnosdb;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=false",
                "spring.datasource.driver-class-name=org.h2.Driver",
                "spring.datasource.username=sa",
                "spring.datasource.password=",
                "spring.jpa.hibernate.ddl-auto=create-drop",
                "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
        }
)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class FullFlowMarcacionIT {

    @Autowired private MarcacionService marcacionService;
    @Autowired private ColaboradorRepository colRepo;
    @Autowired private MarcacionRepository marcacionRepo;
    @Autowired private JornadaRepository jornadaRepo;
    @Autowired private TurnoRepository turnoRepo;
    @Autowired private HorarioRepository horarioRepo;

    @Test
    void flujoIngresoSalidaGeneraJornada() {

        // Crear colaborador
        Colaborador col = new Colaborador();
        col.setNombres("Test");
        col.setApellidos("User");
        col.setDocumento("77777777");
        col.setPassword("123456");
        col.setFechaIngreso(LocalDate.now());
        col.setActivo(true);
        col.setRol(Colaborador.Rol.COLABORADOR);

        Colaborador guardado = colRepo.save(col);
        Long colId = guardado.getId();

        // Crear turno de prueba
        Turno turno = new Turno();
        turno.setNombre("Turno Test");
        turno.setHoraInicio(LocalTime.of(8, 0));
        turno.setHoraFin(LocalTime.of(17, 0));
        turno.setMinutosTolerancia(10);
        turno = turnoRepo.save(turno);

        // Crear horario para hoy para ese colaborador
        Horario horario = new Horario();
        horario.setColaborador(guardado);
        horario.setTurno(turno);

       
        String diaSemana = LocalDate.now().getDayOfWeek().name(); 
        horario.setDiaSemana(diaSemana);

        horarioRepo.save(horario);

        // Registrar INGRESO
        Marcacion ingreso = marcacionService.registrar(colId, Marcacion.Tipo.INGRESO);
        assertNotNull(ingreso.getId());

        // Simular que pasaron 9 horas
        ingreso.setFechaHora(LocalDateTime.now().minusHours(9));
        marcacionRepo.save(ingreso);

        // Registrar SALIDA
        Marcacion salida = marcacionService.registrar(colId, Marcacion.Tipo.SALIDA);
        assertNotNull(salida.getId());

        // Verificar que se generó la jornada
        Jornada jornada = jornadaRepo
                .findByColaborador_IdAndFecha(colId, LocalDate.now())
                .orElseThrow(() -> new AssertionError("La jornada NO fue generada"));

        assertNotNull(jornada.getTurno(), "La jornada no tiene turno asignado");
        System.out.println("Jornada generada -> entrada: " + jornada.getHoraEntrada()
                + ", salida: " + jornada.getHoraSalida()
                + ", turno: " + jornada.getTurno().getNombre());
    }
}

