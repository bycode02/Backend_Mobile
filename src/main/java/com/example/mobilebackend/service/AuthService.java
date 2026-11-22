package com.example.mobilebackend.service;

import com.example.mobilebackend.dto.LoginRequest;
import com.example.mobilebackend.dto.RegistroRequest;
import com.example.mobilebackend.dto.UsuarioDto;
import com.example.mobilebackend.exception.ConflictoException;
import com.example.mobilebackend.exception.CredencialesInvalidasException;
import com.example.mobilebackend.model.Credencial;
import com.example.mobilebackend.model.Role;
import com.example.mobilebackend.model.Usuario;
import com.example.mobilebackend.repository.CredencialRepository;
import com.example.mobilebackend.repository.UsuarioRepository;
import com.example.mobilebackend.security.PasswordHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/** Registro e inicio de sesión (lo que hoy hace AuthRepository en la app). */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final CredencialRepository credencialRepository;
    private final PasswordHasher passwordHasher;
    private final UsuarioService usuarioService;

    /**
     * El registro público siempre crea VENDEDOR. Usuario y credencial se guardan en la
     * misma transacción: si falla la credencial, tampoco queda el usuario.
     */
    @Transactional
    public UsuarioDto registrar(RegistroRequest request) {
        String email = normalizarEmail(request.getEmail());
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictoException("Ya existe una cuenta con ese correo");
        }

        long ahora = System.currentTimeMillis();
        Usuario usuario = new Usuario();
        usuario.setNombre(request.getNombre().trim());
        usuario.setEmail(email);
        usuario.setRole(Role.VENDEDOR);
        usuario.setActivo(true);
        usuario.setCreadoEn(ahora);
        usuario.setActualizadoEn(ahora);
        usuario = usuarioRepository.save(usuario);

        PasswordHasher.Hash hash = passwordHasher.crearHash(request.getPassword());
        Credencial credencial = new Credencial();
        credencial.setUsuario(usuario);
        credencial.setPasswordHash(hash.hash());
        credencial.setPasswordSalt(hash.salt());
        credencialRepository.save(credencial);

        return usuarioService.toDto(usuario);
    }

    /** Rechaza con el mismo mensaje si el correo no existe, la clave no coincide o el usuario está inactivo. */
    @Transactional(readOnly = true)
    public UsuarioDto login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByEmail(normalizarEmail(request.getEmail()))
                .filter(Usuario::isActivo)
                .orElseThrow(CredencialesInvalidasException::new);
        Credencial credencial = credencialRepository.findByUsuarioId(usuario.getId())
                .orElseThrow(CredencialesInvalidasException::new);

        boolean coincide = passwordHasher.verificar(
                request.getPassword(), credencial.getPasswordHash(), credencial.getPasswordSalt());
        if (!coincide) {
            throw new CredencialesInvalidasException();
        }
        return usuarioService.toDto(usuario);
    }

    private String normalizarEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
