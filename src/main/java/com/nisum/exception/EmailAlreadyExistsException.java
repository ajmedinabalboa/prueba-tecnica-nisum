package com.nisum.exception;

/**
 * Excepción lanzada cuando se intenta registrar un usuario con un email que ya existe
 * Implementa patrón Exception para manejo de errores específicos
 */
public class EmailAlreadyExistsException extends RuntimeException {
    
    public EmailAlreadyExistsException(String message) {
        super(message);
    }
    
    public EmailAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }
}