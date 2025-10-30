package com.nisum.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO para respuesta de registro de usuario exitoso
 * Usa Lombok para generar getters, setters, builders y constructores
 * automáticamente
 */
@Schema(description = "Respuesta de registro de usuario exitoso")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationResponse {

    @Schema(description = "ID único del usuario", example = "550e8400-e29b-41d4-a716-446655440000")
    @JsonProperty("id")
    private String id;

    @Schema(description = "Nombre del usuario", example = "Juan Rodriguez")
    @JsonProperty("name")
    private String name;

    @Schema(description = "Email del usuario", example = "juan@rodriguez.org")
    @JsonProperty("email")
    private String email;

    @Schema(description = "Fecha de creación del usuario")
    @JsonProperty("created")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
    private LocalDateTime created;

    @Schema(description = "Fecha de última modificación del usuario")
    @JsonProperty("modified")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
    private LocalDateTime modified;

    @Schema(description = "Fecha de último login del usuario")
    @JsonProperty("lastLogin")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS")
    private LocalDateTime lastLogin;

    @Schema(description = "Token JWT de acceso")
    @JsonProperty("token")
    private String token;

    @Schema(description = "Indica si el usuario está activo", example = "true")
    @JsonProperty("isActive")
    private Boolean isActive;

    @Schema(description = "Lista de teléfonos del usuario")
    @JsonProperty("phones")
    private List<PhoneResponse> phones;
}