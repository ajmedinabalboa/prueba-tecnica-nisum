package com.nisum.exception;

/**
 * Excepción lanzada cuando no se encuentra un usuario
 * Implementa patrón Exception para manejo de errores específicos
 */
public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String message) {
        super(message);
    }

    public UserNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}