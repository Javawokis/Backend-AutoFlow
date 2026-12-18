package com.autoflow.javawokis.repository;

import com.autoflow.javawokis.model.Usuario;
import com.autoflow.javawokis.model.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByRolAndActivoTrue(Rol rol);

    boolean existsByIdAndActivoTrue(Long id);
}
