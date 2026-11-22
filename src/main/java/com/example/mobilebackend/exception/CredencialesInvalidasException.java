package com.example.mobilebackend.exception;

/** Correo o contraseña incorrectos, o usuario inactivo → 401. No dice cuál de los dos falló. */
public class CredencialesInvalidasException extends RuntimeException {
    public CredencialesInvalidasException() {
        super("Correo o contraseña incorrectos");
    }
}
