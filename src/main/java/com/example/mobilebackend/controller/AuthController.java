package com.example.mobilebackend.controller;

import com.example.mobilebackend.dto.LoginRequest;
import com.example.mobilebackend.dto.RegistroRequest;
import com.example.mobilebackend.dto.UsuarioDto;
import com.example.mobilebackend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    /** 201 con el usuario creado; 409 si el correo ya existe. */
    @PostMapping("/registro")
    public ResponseEntity<UsuarioDto> registrar(@Valid @RequestBody RegistroRequest request) {
        UsuarioDto creado = authService.registrar(request);
        return ResponseEntity.created(URI.create("/api/usuarios/" + creado.getId())).body(creado);
    }

    /** 200 con el usuario; 401 si el correo o la contraseña no coinciden. */
    @PostMapping("/login")
    public ResponseEntity<UsuarioDto> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
