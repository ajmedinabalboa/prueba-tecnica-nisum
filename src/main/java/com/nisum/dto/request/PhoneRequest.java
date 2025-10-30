package com.nisum.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * DTO para recibir datos de teléfono en el registro
 * Usa Lombok para generar getters, setters, builders y constructores
 * automáticamente
 */
@Schema(description = "Datos del teléfono del usuario")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhoneRequest {

    @Schema(description = "Número de teléfono", example = "1234567")
    @NotBlank(message = "El número de teléfono es obligatorio")
    @Pattern(regexp = "^[0-9]+$", message = "El número debe contener solo dígitos")
    @Size(min = 7, max = 20, message = "El número debe tener entre 7 y 20 dígitos")
    @JsonProperty("number")
    private String number;

    @Schema(description = "Código de ciudad", example = "1")
    @NotBlank(message = "El código de ciudad es obligatorio")
    @Pattern(regexp = "^[0-9]+$", message = "El código de ciudad debe contener solo dígitos")
    @Size(min = 1, max = 10, message = "El código de ciudad debe tener entre 1 y 10 dígitos")
    @JsonProperty("citycode")
    private String citycode;

    @Schema(description = "Código de país", example = "57")
    @NotBlank(message = "El código de país es obligatorio")
    @Pattern(regexp = "^[0-9]+$", message = "El código de país debe contener solo dígitos")
    @Size(min = 1, max = 10, message = "El código de país debe tener entre 1 y 10 dígitos")
    @JsonProperty("countrycode") // Corregido para usar el nombre correcto
    private String countrycode;
}