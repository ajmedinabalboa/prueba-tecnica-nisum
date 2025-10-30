package com.nisum.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

/**
 * Entidad Phone que representa un teléfono de un usuario
 * Usa Lombok para generar getters, setters, builders y constructores
 * automáticamente
 */
@Entity
@Table(name = "phones", indexes = {
        @Index(name = "idx_phone_user", columnList = "user_id"),
        @Index(name = "idx_phone_number", columnList = "number, citycode, countrycode")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(exclude = "user") // Excluir user para evitar referencias circulares
public class Phone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "number", nullable = false, length = 20)
    private String number;

    @Column(name = "citycode", nullable = false, length = 10)
    private String citycode;

    @Column(name = "countrycode", nullable = false, length = 10)
    private String countrycode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @JsonIgnore // Evita serialización circular
    private User user;

    /**
     * Método de utilidad para obtener el número completo
     */
    public String getFullNumber() {
        return String.format("+%s-%s-%s", countrycode, citycode, number);
    }
}