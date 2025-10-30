package com.nisum.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Entidad User que representa un usuario en el sistema
 * Usa Lombok para generar getters, setters, builders y constructores
 * automáticamente
 */
@Entity
@Table(name = "users", indexes = {
        @Index(name = "idx_user_email", columnList = "email", unique = true),
        @Index(name = "idx_user_created", columnList = "created")
})
@Data
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class User {

    @Id
    @Column(name = "id", columnDefinition = "VARCHAR(36)")
    @Builder.Default
    private String id = UUID.randomUUID().toString();

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "created", nullable = false)
    @Builder.Default
    private LocalDateTime created = LocalDateTime.now();

    @Column(name = "modified", nullable = false)
    @Builder.Default
    private LocalDateTime modified = LocalDateTime.now();

    @Column(name = "last_login", nullable = false)
    @Builder.Default
    private LocalDateTime lastLogin = LocalDateTime.now();

    @Column(name = "token", columnDefinition = "TEXT")
    private String token;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private List<Phone> phones;

    // Métodos de actualización personalizados
    @PreUpdate
    protected void onUpdate() {
        this.modified = LocalDateTime.now();
    }

    public void updateLastLogin() {
        this.lastLogin = LocalDateTime.now();
        this.modified = LocalDateTime.now();
    }

    public void deactivate() {
        this.isActive = false;
        this.modified = LocalDateTime.now();
    }

    public void activate() {
        this.isActive = true;
        this.modified = LocalDateTime.now();
    }

    // Setter personalizado para mantener relación bidireccional
    public void setPhones(List<Phone> phones) {
        this.phones = phones;
        if (phones != null) {
            phones.forEach(phone -> phone.setUser(this));
        }
    }
}