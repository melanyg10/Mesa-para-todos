package com.example.demo.application.exception;

public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("El correo o la contraseña son incorrectos");
    }
}
