package com.javawokies.AutoFlow.repository;

import com.javawokies.AutoFlow.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email); // login / springSecurity
    boolean existsByEmail(String email);         // validar registro
    List<Usuario> findByActivoTrue();
}
