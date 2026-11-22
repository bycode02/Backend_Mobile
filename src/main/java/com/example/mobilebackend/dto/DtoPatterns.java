package com.example.mobilebackend.dto;

/** Expresiones regulares compartidas por los DTO (las mismas que usa la app). */
public final class DtoPatterns {

    /** Igual que AuthValidator de la app; admite espacios alrededor porque luego se recortan. */
    public static final String EMAIL = "^\\s*[^\\s@]+@[^\\s@.]+(?:\\.[^\\s@.]+)+\\s*$";

    private DtoPatterns() {
    }
}
