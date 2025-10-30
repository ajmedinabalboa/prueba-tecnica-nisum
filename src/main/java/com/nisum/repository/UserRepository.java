package com.nisum.repository;

import com.nisum.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository para entidad User
 * Extiende JpaRepository para operaciones CRUD básicas
 * Implementa patrón Repository para abstracción de datos
 */
@Repository
public interface UserRepository extends JpaRepository<User, String> {

    /**
     * Busca un usuario por email
     * Patrón Specification para consultas específicas
     */
    Optional<User> findByEmail(String email);

    /**
     * Verifica si existe un usuario con el email dado
     * Optimización para evitar cargar toda la entidad
     */
    boolean existsByEmail(String email);

    /**
     * Busca usuarios activos
     */
    List<User> findByIsActiveTrue();

    /**
     * Busca usuarios inactivos
     */
    List<User> findByIsActiveFalse();

    /**
     * Busca usuarios creados después de una fecha
     */
    List<User> findByCreatedAfter(LocalDateTime date);

    /**
     * Busca usuarios por nombre (ignorando mayúsculas/minúsculas)
     */
    List<User> findByNameContainingIgnoreCase(String name);

    /**
     * Busca usuarios con último login anterior a una fecha
     * Útil para identificar usuarios inactivos
     */
    @Query("SELECT u FROM User u WHERE u.lastLogin < :date AND u.isActive = true")
    List<User> findInactiveUsersSince(@Param("date") LocalDateTime date);

    /**
     * Cuenta usuarios activos
     */
    @Query("SELECT COUNT(u) FROM User u WHERE u.isActive = true")
    long countActiveUsers();

    /**
     * Busca usuarios por email y que estén activos
     * Combinación de criterios para autenticación
     */
    @Query("SELECT u FROM User u WHERE u.email = :email AND u.isActive = true")
    Optional<User> findActiveUserByEmail(@Param("email") String email);

    /**
     * Busca usuarios con tokens válidos (no nulos y no vacíos)
     */
    @Query("SELECT u FROM User u WHERE u.token IS NOT NULL AND u.token != '' AND u.isActive = true")
    List<User> findUsersWithValidTokens();

    /**
     * Actualiza el último login de un usuario
     */
    @Query("UPDATE User u SET u.lastLogin = :lastLogin, u.modified = :modified WHERE u.id = :userId")
    int updateLastLogin(@Param("userId") String userId,
            @Param("lastLogin") LocalDateTime lastLogin,
            @Param("modified") LocalDateTime modified);
}