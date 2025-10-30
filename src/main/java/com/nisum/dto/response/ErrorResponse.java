package com.nisum.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * DTO para respuestas de error siguiendo el formato requerido
 * Usa Lombok para generar getters, setters, builders y constructores
 * automáticamente
 */
@Schema(description = "Respuesta de error del API")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ErrorResponse {

    @Schema(description = "Mensaje de error", example = "El correo ya esta registrado")
    @JsonProperty("mensaje")
    private String mensaje;

    /**
     * Factory method para crear respuesta de email duplicado
     */
    public static ErrorResponse emailAlreadyExists() {
        return new ErrorResponse("El correo ya esta registrado");
    }

    /**
     * Factory method para crear respuesta de error de validación
     */
    public static ErrorResponse validationError(String campo, String error) {
        return new ErrorResponse(String.format("Error en campo %s: %s", campo, error));
    }

    /**
     * Factory method para crear respuesta de error genérico
     */
    public static ErrorResponse genericError(String mensaje) {
        return new ErrorResponse(mensaje);
    }

    /**
     * Factory method para crear respuesta de error interno
     */
    public static ErrorResponse internalError() {
        return new ErrorResponse("Error interno del servidor");
    }

    /**
     * Factory method para crear respuesta de error de formato
     */
    public static ErrorResponse formatError(String mensaje) {
        return new ErrorResponse(mensaje);
    }
}