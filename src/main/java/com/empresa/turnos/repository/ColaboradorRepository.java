// src/main/java/com/empresa/turnos/repository/ColaboradorRepository.java
package com.empresa.turnos.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.empresa.turnos.entity.Colaborador;

public interface ColaboradorRepository extends JpaRepository<Colaborador, Long> {
    Optional<Colaborador> findByDocumentoAndActivoTrue(String documento);
}



