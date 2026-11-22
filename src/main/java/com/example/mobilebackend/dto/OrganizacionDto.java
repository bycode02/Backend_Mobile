package com.example.mobilebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganizacionDto {

    // null al crear: el id lo asigna el servidor.
    private Long id;

    @NotBlank(message = "Ingresa el nombre de la organización")
    @Size(max = 150, message = "Usa como máximo 150 caracteres")
    private String nombre;

    @NotBlank(message = "Selecciona un tipo de organización")
    private String tipo;

    @NotBlank(message = "Indica el rubro")
    @Size(max = 100, message = "Usa como máximo 100 caracteres")
    private String rubro;

    @NotBlank(message = "Indica la comuna")
    @Size(max = 100, message = "Usa como máximo 100 caracteres")
    private String comuna;

    @NotBlank(message = "Indica la región")
    @Size(max = 100, message = "Usa como máximo 100 caracteres")
    private String region;

    @Size(max = 200, message = "Usa como máximo 200 caracteres")
    private String sitioWeb;

    @Size(max = 2000, message = "Usa como máximo 2000 caracteres")
    private String observaciones;
}
