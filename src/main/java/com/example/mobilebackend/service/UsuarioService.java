package com.example.mobilebackend.service;

import com.example.mobilebackend.dto.UsuarioDto;
import com.example.mobilebackend.exception.RecursoNoEncontradoException;
import com.example.mobilebackend.model.Usuario;
import com.example.mobilebackend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    /** Usuarios ordenados por nombre (para elegir el responsable de una oportunidad). */
    public List<UsuarioDto> listar() {
        return usuarioRepository.findAllByOrderByNombreAsc().stream().map(this::toDto).toList();
    }

    public UsuarioDto buscar(Long id) {
        return usuarioRepository.findById(id)
                .map(this::toDto)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + id));
    }

    /** Público porque AuthService también devuelve usuarios. Nunca incluye la contraseña. */
    public UsuarioDto toDto(Usuario usuario) {
        return UsuarioDto.builder()
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .role(usuario.getRole())
                .isActive(usuario.isActivo())
                .createAt(usuario.getCreadoEn())
                .updateAt(usuario.getActualizadoEn())
                .build();
    }
}
