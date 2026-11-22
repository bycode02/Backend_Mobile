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
public class SeguimientoDto {

    private Long id;

    // Viene en la ruta /api/oportunidades/{id}/seguimientos; aquí solo en las respuestas.
    private Long oportunidadId;

    // Usuario de la sesión que registra la acción.
    private Long usuarioId;

    @NotBlank(message = "Selecciona el tipo de acción")
    private String tipoAccion;

    // "Hora de reloj" (medianoche UTC + minutos). Si no viene, se usa la hora actual de Chile.
    private Long fechaHora;

    @NotBlank(message = "Describe el resultado de la acción")
    @Size(max = 2000, message = "Usa como máximo 2000 caracteres")
    private String resultado;

    private Long contactoId;

    private String proximaAccion;

    private Long fechaProximoSeguimiento;

    @Size(max = 2000, message = "Usa como máximo 2000 caracteres")
    private String observaciones;

    // Solo al registrar: estado al que pasa la oportunidad (casilla "Cambiar el estado a ...").
    private String nuevoEstado;

    // --- Solo en las respuestas ---
    private String usuarioNombre;
    private String contactoNombre;
}
