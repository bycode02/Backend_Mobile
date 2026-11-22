package com.example.mobilebackend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequest {

    @NotBlank(message = "Ingresa tu correo electrónico")
    private String email;

    @NotBlank(message = "Ingresa tu contraseña")
    private String password;
}
