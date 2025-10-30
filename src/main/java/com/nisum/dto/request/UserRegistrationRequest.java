package com.nisum.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

/**
 * DTO para recibir datos de registro de usuario
 * Usa Lombok para generar getters, setters, builders y constructores
 * automáticamente
 */
@Schema(description = "Datos para registro de usuario")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationRequest {

    @Schema(description = "Nombre completo del usuario", example = "Juan Rodriguez")
    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    @JsonProperty("name")
    private String name;

    @Schema(description = "Correo electrónico del usuario", example = "juan@rodriguez.cl")
    @NotBlank(message = "El email es obligatorio")
    @Pattern(regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", message = "El correo debe tener un formato válido (ejemplo@dominio.com)")
    @JsonProperty("email")
    private String email;

    @Schema(description = "Contraseña del usuario", example = "Hunter123!")
    @NotBlank(message = "La contraseña es obligatoria")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$", message = "La contraseña debe tener al menos 8 caracteres, incluir mayúscula, minúscula, número y carácter especial")
    @JsonProperty("password")
    private String password;

    @Schema(description = "Lista de teléfonos del usuario")
    @NotEmpty(message = "Debe proporcionar al menos un teléfono")
    @Valid
    @JsonProperty("phones")
    private List<PhoneRequest> phones;
}