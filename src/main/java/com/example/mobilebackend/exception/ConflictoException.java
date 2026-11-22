package com.example.mobilebackend.exception;

/** La operación choca con datos existentes (correo repetido, registro en uso) → 409. */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
