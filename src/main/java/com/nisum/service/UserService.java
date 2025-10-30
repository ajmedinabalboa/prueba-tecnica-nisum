package com.nisum.service;

import com.nisum.dto.request.UserRegistrationRequest;
import com.nisum.dto.response.UserRegistrationResponse;

import java.util.List;

/**
 * Interface del servicio para manejo de usuarios
 * Define el contrato para operaciones de usuarios
 */
public interface UserService {

    /**
     * Registra un nuevo usuario
     * 
     * @param request Datos del usuario a registrar
     * @return Respuesta con los datos del usuario registrado
     */
    UserRegistrationResponse registerUser(UserRegistrationRequest request);

    /**
     * Busca un usuario por email
     * 
     * @param email Email del usuario
     * @return Datos del usuario encontrado
     */
    UserRegistrationResponse findUserByEmail(String email);

    /**
     * Busca un usuario por ID
     * 
     * @param id ID del usuario
     * @return Datos del usuario encontrado
     */
    UserRegistrationResponse findUserById(String id);

    /**
     * Lista todos los usuarios activos
     * 
     * @return Lista de usuarios activos
     */
    List<UserRegistrationResponse> findAllActiveUsers();

    /**
     * Valida un token JWT para un usuario
     * 
     * @param token Token JWT a validar
     * @param email Email del usuario
     * @return true si el token es válido, false en caso contrario
     */
    boolean validateUserToken(String token, String email);

    /**
     * Actualiza el último login de un usuario
     * 
     * @param userId ID del usuario
     */
    void updateLastLogin(String userId);

    /**
     * Desactiva un usuario
     * 
     * @param userId ID del usuario
     */
    void deactivateUser(String userId);

    /**
     * Activa un usuario
     * 
     * @param userId ID del usuario
     */
    void activateUser(String userId);

    /**
     * Verifica si un email ya existe
     * 
     * @param email Email a verificar
     * @return true si el email existe, false en caso contrario
     */
    boolean emailExists(String email);

    /**
     * Cuenta usuarios activos
     * 
     * @return Número de usuarios activos
     */
    long countActiveUsers();
}