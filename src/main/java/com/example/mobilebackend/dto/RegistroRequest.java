package com.example.mobilebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegistroRequest {

    @NotBlank(message = "Ingresa tu nombre")
    @Size(max = 100, message = "Usa como máximo 100 caracteres")
    private String nombre;

    @NotBlank(message = "Ingresa tu correo electrónico")
    @Pattern(regexp = DtoPatterns.EMAIL, message = "Ingresa un correo válido")
    private String email;

    @NotBlank(message = "Ingresa una contraseña")
    @Size(min = 8, message = "Usa al menos 8 caracteres")
    private String password;
}
