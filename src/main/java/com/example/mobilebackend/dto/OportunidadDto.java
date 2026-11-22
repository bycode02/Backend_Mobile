package com.example.mobilebackend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Mismos campos que OportunidadDto de la app Android, más los datos de detalle
 * (nombres del responsable, evento y organización) que solo van en las respuestas.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OportunidadDto {

    private Long id;

    @NotBlank(message = "Ingresa el nombre de la oportunidad")
    @Size(max = 150, message = "Usa como máximo 150 caracteres")
    private String nombre;

    @NotBlank(message = "Selecciona un tipo")
    private String tipo;

    @NotBlank(message = "Ingresa una descripción")
    @Size(max = 2000, message = "Usa como máximo 2000 caracteres")
    private String descripcion;

    @NotBlank(message = "Indica la fuente de información")
    @Size(max = 200, message = "Usa como máximo 200 caracteres")
    private String fuente;

    @NotBlank(message = "Selecciona una prioridad")
    private String prioridad;

    @NotBlank(message = "Selecciona un potencial")
    private String potencial;

    // Si viene vacío al crear, queda "Evento identificado".
    private String estado;

    @Size(max = 2000, message = "Usa como máximo 2000 caracteres")
    private String observaciones;

    private Long responsableId;

    // Las asigna el servidor (fechaDeteccion se respeta si la app la envía al crear).
    private Long fechaDeteccion;
    private Long ultimaActualizacion;

    @Size(max = 200, message = "Usa como máximo 200 caracteres")
    private String referenciaGeografica;

    @NotNull(message = "Selecciona el evento de la oportunidad")
    private Long eventoId;

    // --- Solo en las respuestas ---
    private String responsableNombre;
    private String eventoNombre;
    private String organizacionNombre;
    private Long eventoFecha;
    private String eventoComuna;
    private String eventoRegion;
}
