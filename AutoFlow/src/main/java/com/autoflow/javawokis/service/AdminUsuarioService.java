package com.autoflow.javawokis.service;

import com.autoflow.javawokis.dto.AdminUsuarioResponse;
import com.autoflow.javawokis.dto.PageResponse;
import com.autoflow.javawokis.exception.ConflictoException;
import com.autoflow.javawokis.exception.RecursoNoEncontradoException;
import com.autoflow.javawokis.model.Rol;
import com.autoflow.javawokis.model.Usuario;
import com.autoflow.javawokis.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reglas: nadie se desactiva a sí mismo y siempre queda al menos un administrador activo. */
@Service
@RequiredArgsConstructor
public class AdminUsuarioService {

    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public PageResponse<AdminUsuarioResponse> listar(int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "fechaRegistro"));
        return PageResponse.from(usuarioRepository.findAll(pageable), AdminUsuarioResponse::from);
    }

    @Transactional
    public AdminUsuarioResponse cambiarEstado(Long id, boolean activo, Long administradorId) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        if (!activo && usuario.getId().equals(administradorId)) {
            throw new ConflictoException("No puedes desactivar tu propia cuenta administrativa");
        }
        if (!activo && usuario.getRol() == Rol.ADMIN
                && usuarioRepository.countByRolAndActivoTrue(Rol.ADMIN) <= 1) {
            throw new ConflictoException("No puedes desactivar al último administrador activo");
        }

        usuario.setActivo(activo);
        return AdminUsuarioResponse.from(usuarioRepository.save(usuario));
    }
}
