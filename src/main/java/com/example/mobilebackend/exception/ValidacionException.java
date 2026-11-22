package com.example.mobilebackend.exception;

import java.util.Map;

/**
 * Reglas que no se pueden expresar con anotaciones en el DTO (valores de las listas,
 * comparaciones entre campos, registros relacionados que no existen) → 400.
 */
public class ValidacionException extends RuntimeException {

    private final Map<String, String> errores;

    public ValidacionException(Map<String, String> errores) {
        super("Hay campos con errores");
        this.errores = Map.copyOf(errores);
    }

    public Map<String, String> getErrores() {
        return errores;
    }

    /** Lanza la excepción solo si se encontró algún error. */
    public static void lanzarSiHay(Map<String, String> errores) {
        if (!errores.isEmpty()) {
            throw new ValidacionException(errores);
        }
    }
}
