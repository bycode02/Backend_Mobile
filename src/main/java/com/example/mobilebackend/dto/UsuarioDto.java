package com.example.mobilebackend.dto;

import com.example.mobilebackend.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Usuario sin contraseña. Los nombres de los campos son los de UsuarioEntity en la app
 * (isActive, createAt, updateAt) para que el mapeo en Retrofit sea directo.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsuarioDto {
    private Long id;
    private String nombre;
    private String email;
    private Role role;
    private Boolean isActive;
    private Long createAt;
    private Long updateAt;
}
