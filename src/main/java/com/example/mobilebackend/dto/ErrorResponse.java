package com.example.mobilebackend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Cuerpo de todas las respuestas de error.
 * errores: campo → mensaje (por ejemplo "eventoId" → "Selecciona el evento de la oportunidad"),
 * para mostrarlo bajo el campo correspondiente en la app.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public class ErrorResponse {
    private String mensaje;
    private Map<String, String> errores;

    public ErrorResponse(String mensaje) {
        this.mensaje = mensaje;
    }
}
