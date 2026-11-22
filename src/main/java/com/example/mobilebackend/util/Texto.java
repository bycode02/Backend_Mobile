package com.example.mobilebackend.util;

import java.util.Locale;

/** Normalización de textos que llegan en los DTO. */
public final class Texto {

    /** null → "", y sin espacios al inicio ni al final. */
    public static String limpio(String valor) {
        return valor == null ? "" : valor.trim();
    }

    /** Texto vacío → null (para filtros opcionales). */
    public static String opcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    /** Texto de búsqueda en minúsculas, o null si viene vacío. */
    public static String busqueda(String valor) {
        String texto = opcional(valor);
        return texto == null ? null : texto.toLowerCase(Locale.ROOT);
    }

    private Texto() {
    }
}
