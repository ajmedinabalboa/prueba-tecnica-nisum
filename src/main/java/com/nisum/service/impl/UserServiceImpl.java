package com.nisum.service.impl;

import com.nisum.dto.request.UserRegistrationRequest;
import com.nisum.dto.response.UserRegistrationResponse;
import com.nisum.entity.User;
import com.nisum.exception.EmailAlreadyExistsException;
import com.nisum.exception.UserNotFoundException;
import com.nisum.mapper.UserMapper;
import com.nisum.repository.UserRepository;
import com.nisum.service.JwtService;
import com.nisum.service.UserService;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Implementación del servicio para manejo de usuarios
 * Implementa patrón Service para lógica de negocio
 * Implementa patrón Strategy para validaciones
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.validation.email.regex}")
    private String emailRegex;

    @Value("${app.validation.password.regex}")
    private String passwordRegex;

    public UserServiceImpl(UserRepository userRepository,
            UserMapper userMapper,
            JwtService jwtService,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registra un nuevo usuario
     * Patrón Template Method para proceso de registro
     */
    @Override
    public UserRegistrationResponse registerUser(UserRegistrationRequest request) {
        // Validaciones
        validateUserRequest(request);

        // Verificar si el email ya existe
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("El correo ya esta registrado");
        }

        // Convertir DTO a entidad
        User user = userMapper.toEntity(request);

        // Encriptar contraseña
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Establecer relación bidireccional con teléfonos
        if (user.getPhones() != null) {
            user.getPhones().forEach(phone -> phone.setUser(user));
        }

        // Guardar usuario
        User savedUser = userRepository.save(user);

        // Generar token JWT
        String token = jwtService.generateToken(savedUser.getEmail(), savedUser.getId());
        savedUser.setToken(token);

        // Actualizar usuario con token
        savedUser = userRepository.save(savedUser);

        // Convertir entidad a DTO de respuesta
        return userMapper.toResponse(savedUser);
    }

    /**
     * Valida la request de registro de usuario
     * Patrón Strategy para diferentes tipos de validación
     */
    private void validateUserRequest(UserRegistrationRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La request no puede ser nula");
        }

        // Validar formato de email
        if (!isValidEmail(request.getEmail())) {
            throw new IllegalArgumentException("El correo debe tener un formato válido (ejemplo@dominio.com)");
        }

        // Validar formato de contraseña
        if (!isValidPassword(request.getPassword())) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres, incluir mayúscula, minúscula, número y carácter especial");
        }

        // Validar teléfonos
        if (request.getPhones() == null || request.getPhones().isEmpty()) {
            throw new IllegalArgumentException("Debe proporcionar al menos un teléfono");
        }

        // Validar cada teléfono
        request.getPhones().forEach(this::validatePhone);
    }

    /**
     * Valida el formato del email usando regex configurada
     */
    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return Pattern.matches(emailRegex, email);
    }

    /**
     * Valida el formato de la contraseña usando regex configurada
     */
    private boolean isValidPassword(String password) {
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        return Pattern.matches(passwordRegex, password);
    }

    /**
     * Valida un teléfono individual
     */
    private void validatePhone(com.nisum.dto.request.PhoneRequest phone) {
        if (phone == null) {
            throw new IllegalArgumentException("El teléfono no puede ser nulo");
        }

        if (phone.getNumber() == null || phone.getNumber().trim().isEmpty()) {
            throw new IllegalArgumentException("El número de teléfono es obligatorio");
        }

        if (phone.getCitycode() == null || phone.getCitycode().trim().isEmpty()) {
            throw new IllegalArgumentException("El código de ciudad es obligatorio");
        }

        if (phone.getCountrycode() == null || phone.getCountrycode().trim().isEmpty()) {
            throw new IllegalArgumentException("El código de país es obligatorio");
        }

        // Validar que solo contengan números
        if (!phone.getNumber().matches("^[0-9]+$")) {
            throw new IllegalArgumentException("El número debe contener solo dígitos");
        }

        if (!phone.getCitycode().matches("^[0-9]+$")) {
            throw new IllegalArgumentException("El código de ciudad debe contener solo dígitos");
        }

        if (!phone.getCountrycode().matches("^[0-9]+$")) {
            throw new IllegalArgumentException("El código de país debe contener solo dígitos");
        }
    }

    /**
     * Busca un usuario por email
     */
    @Override
    @Transactional(readOnly = true)
    public UserRegistrationResponse findUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));

        return userMapper.toResponse(user);
    }

    /**
     * Busca un usuario por ID
     */
    @Override
    @Transactional(readOnly = true)
    public UserRegistrationResponse findUserById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));

        return userMapper.toResponse(user);
    }

    /**
     * Lista todos los usuarios activos
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserRegistrationResponse> findAllActiveUsers() {
        List<User> users = userRepository.findByIsActiveTrue();
        return users.stream()
                .map(userMapper::toResponse)
                .toList();
    }

    /**
     * Valida un token JWT
     */
    @Override
    public boolean validateUserToken(String token, String email) {
        return jwtService.validateToken(token, email);
    }

    /**
     * Actualiza el último login de un usuario
     */
    @Override
    public void updateLastLogin(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));

        user.updateLastLogin();
        userRepository.save(user);
    }

    /**
     * Desactiva un usuario
     */
    @Override
    public void deactivateUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));

        user.deactivate();
        userRepository.save(user);
    }

    /**
     * Activa un usuario
     */
    @Override
    public void activateUser(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado"));

        user.activate();
        userRepository.save(user);
    }

    /**
     * Verifica si un email ya existe
     */
    @Override
    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    /**
     * Cuenta usuarios activos
     */
    @Override
    @Transactional(readOnly = true)
    public long countActiveUsers() {
        return userRepository.countActiveUsers();
    }
}