package com.example.mobilebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactoDto {

    private Long id;

    @NotBlank(message = "Ingresa el nombre del contacto")
    @Size(max = 100, message = "Usa como máximo 100 caracteres")
    private String nombre;

    @NotNull(message = "Selecciona una organización")
    private Long organizacionId;

    // Solo en las respuestas.
    private String organizacionNombre;

    @NotBlank(message = "Indica el cargo o función")
    @Size(max = 100, message = "Usa como máximo 100 caracteres")
    private String cargo;

    @NotBlank(message = "Selecciona un área")
    private String area;

    @Size(max = 150, message = "Usa como máximo 150 caracteres")
    private String correo;

    @Size(max = 20, message = "Usa como máximo 20 caracteres")
    private String telefono;

    @NotBlank(message = "Selecciona un medio de contacto")
    private String medioPreferente;

    @NotBlank(message = "Selecciona un estado")
    private String estado;

    private Long fechaUltimoContacto;

    @Size(max = 2000, message = "Usa como máximo 2000 caracteres")
    private String observaciones;
}
