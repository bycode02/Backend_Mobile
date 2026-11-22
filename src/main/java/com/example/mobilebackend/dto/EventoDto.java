package com.example.mobilebackend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
public class EventoDto {

    private Long id;

    @NotBlank(message = "Ingresa el nombre del evento")
    @Size(max = 150, message = "Usa como máximo 150 caracteres")
    private String nombre;

    @NotBlank(message = "Selecciona un tipo de evento")
    private String tipo;

    @Size(max = 2000, message = "Usa como máximo 2000 caracteres")
    private String descripcion;

    // Medianoche UTC en milisegundos.
    @NotNull(message = "Selecciona la fecha del evento")
    private Long fechaInicio;

    // Minutos desde la medianoche (0 a 1439).
    @NotNull(message = "Selecciona la hora de inicio")
    @Min(value = 0, message = "Hora no válida")
    @Max(value = 1439, message = "Hora no válida")
    private Integer horaInicio;

    @NotNull(message = "Selecciona la hora de término")
    @Min(value = 0, message = "Hora no válida")
    @Max(value = 1439, message = "Hora no válida")
    private Integer horaTermino;

    @NotBlank(message = "Indica la comuna")
    @Size(max = 100, message = "Usa como máximo 100 caracteres")
    private String comuna;

    @NotBlank(message = "Indica la región")
    @Size(max = 100, message = "Usa como máximo 100 caracteres")
    private String region;

    @NotNull(message = "Selecciona la organización responsable")
    private Long organizacionId;

    // Solo en las respuestas.
    private String organizacionNombre;

    @NotBlank(message = "Indica el público esperado")
    @Size(max = 200, message = "Usa como máximo 200 caracteres")
    private String publicoEsperado;

    @Size(max = 2000, message = "Usa como máximo 2000 caracteres")
    private String condiciones;
}
