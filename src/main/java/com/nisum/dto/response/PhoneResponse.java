package com.nisum.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

/**
 * DTO para respuesta de teléfono en las respuestas del API
 * Usa Lombok para generar getters, setters, builders y constructores
 * automáticamente
 */
@Schema(description = "Información del teléfono del usuario")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhoneResponse {

    @Schema(description = "ID del teléfono", example = "1")
    @JsonProperty("id")
    private Long id;

    @Schema(description = "Número de teléfono", example = "1234567")
    @JsonProperty("number")
    private String number;

    @Schema(description = "Código de ciudad", example = "1")
    @JsonProperty("citycode")
    private String citycode;

    @Schema(description = "Código de país", example = "57")
    @JsonProperty("countrycode")
    private String countrycode;

    /**
     * Método de utilidad para obtener el número completo
     */
    public String getFullNumber() {
        return String.format("+%s-%s-%s", countrycode, citycode, number);
    }
}