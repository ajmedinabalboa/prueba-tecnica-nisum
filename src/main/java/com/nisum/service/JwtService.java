package com.nisum.service;

import java.util.Date;
import java.util.Map;
import java.util.function.Function;
import io.jsonwebtoken.Claims;

/**
 * Interface del servicio para manejo de JWT (JSON Web Tokens)
 * Define el contrato para operaciones de tokens JWT
 */
public interface JwtService {

    /**
     * Genera un token JWT para un usuario
     * 
     * @param email  Email del usuario
     * @param userId ID del usuario
     * @return Token JWT generado
     */
    String generateToken(String email, String userId);

    /**
     * Genera un token JWT con claims personalizados
     * 
     * @param email       Email del usuario
     * @param userId      ID del usuario
     * @param extraClaims Claims adicionales
     * @return Token JWT generado
     */
    String generateToken(String email, String userId, Map<String, Object> extraClaims);

    /**
     * Extrae el email (subject) del token
     * 
     * @param token Token JWT
     * @return Email del usuario
     */
    String extractEmail(String token);

    /**
     * Extrae el ID de usuario del token
     * 
     * @param token Token JWT
     * @return ID del usuario
     */
    String extractUserId(String token);

    /**
     * Extrae la fecha de expiración del token
     * 
     * @param token Token JWT
     * @return Fecha de expiración
     */
    Date extractExpiration(String token);

    /**
     * Extrae un claim específico del token
     * 
     * @param token          Token JWT
     * @param claimsResolver Función para resolver el claim
     * @param <T>            Tipo del claim
     * @return Valor del claim
     */
    <T> T extractClaim(String token, Function<Claims, T> claimsResolver);

    /**
     * Verifica si el token ha expirado
     * 
     * @param token Token JWT
     * @return true si está expirado, false en caso contrario
     */
    boolean isTokenExpired(String token);

    /**
     * Valida si el token es válido para el usuario
     * 
     * @param token Token JWT
     * @param email Email del usuario
     * @return true si el token es válido, false en caso contrario
     */
    boolean validateToken(String token, String email);

    /**
     * Valida si el token es válido (sin verificar usuario específico)
     * 
     * @param token Token JWT
     * @return true si el token es válido, false en caso contrario
     */
    boolean validateToken(String token);

    /**
     * Obtiene información del issuer
     * 
     * @return Issuer configurado
     */
    String getIssuer();

    /**
     * Obtiene el tiempo de expiración configurado
     * 
     * @return Tiempo de expiración en milisegundos
     */
    Long getJwtExpiration();

    /**
     * Calcula el tiempo restante de vida del token en milisegundos
     * 
     * @param token Token JWT
     * @return Tiempo restante en milisegundos
     */
    long getTokenRemainingTime(String token);

    /**
     * Verifica si el token necesita ser renovado (menos de 1 hora de vida)
     * 
     * @param token Token JWT
     * @return true si necesita renovación, false en caso contrario
     */
    boolean shouldRenewToken(String token);
}