package com.nisum.service.impl;

import com.nisum.dto.request.PhoneRequest;
import com.nisum.dto.request.UserRegistrationRequest;
import com.nisum.dto.response.UserRegistrationResponse;
import com.nisum.entity.Phone;
import com.nisum.entity.User;
import com.nisum.exception.EmailAlreadyExistsException;
import com.nisum.exception.UserNotFoundException;
import com.nisum.mapper.UserMapper;
import com.nisum.repository.UserRepository;
import com.nisum.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests unitarios para UserServiceImpl
 * Implementa patrón AAA (Arrange, Act, Assert)
 * Mockea las dependencias de UserServiceImpl para aislar la unidad bajo test
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private UserRegistrationRequest validRequest;
    private User validUser;
    private UserRegistrationResponse validResponse;

    @BeforeEach
    void setUp() {
        // Configurar propiedades de validación usando ReflectionTestUtils
        ReflectionTestUtils.setField(userService, "emailRegex", "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
        ReflectionTestUtils.setField(userService, "passwordRegex",
                "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$");

        // Arrange - Datos de prueba
        PhoneRequest phoneRequest = PhoneRequest.builder()
                .number("1234567")
                .citycode("1")
                .countrycode("57")
                .build();

        validRequest = UserRegistrationRequest.builder()
                .name("John Doe")
                .email("john.doe@example.com")
                .password("Password123!")
                .phones(Arrays.asList(phoneRequest))
                .build();

        Phone phone = Phone.builder()
                .number("1234567")
                .citycode("1")
                .countrycode("57")
                .build();

        validUser = User.builder()
                .id(UUID.randomUUID().toString())
                .name("John Doe")
                .email("john.doe@example.com")
                .password("encodedPassword")
                .phones(Arrays.asList(phone))
                .created(LocalDateTime.now())
                .modified(LocalDateTime.now())
                .lastLogin(LocalDateTime.now())
                .isActive(true)
                .build();

        validResponse = UserRegistrationResponse.builder()
                .id(validUser.getId())
                .created(validUser.getCreated())
                .modified(validUser.getModified())
                .lastLogin(validUser.getLastLogin())
                .token("jwt-token")
                .isActive(true)
                .build();
    }

    @Test
    void registerUser_WithValidRequest_ShouldReturnUserRegistrationResponse() {
        // Arrange
        when(userRepository.existsByEmail(validRequest.getEmail())).thenReturn(false);
        when(userMapper.toEntity(validRequest)).thenReturn(validUser);
        when(passwordEncoder.encode(validRequest.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(validUser);
        when(jwtService.generateToken(eq(validUser.getEmail()), eq(validUser.getId()))).thenReturn("jwt-token");
        when(userMapper.toResponse(validUser)).thenReturn(validResponse);

        // Act
        UserRegistrationResponse result = userService.registerUser(validRequest);

        // Assert
        assertNotNull(result);
        assertEquals(validResponse.getId(), result.getId());
        assertEquals("jwt-token", result.getToken());
        assertTrue(result.getIsActive());

        verify(userRepository).existsByEmail(validRequest.getEmail());
        verify(userMapper).toEntity(validRequest);
        verify(passwordEncoder).encode(validRequest.getPassword());
        verify(userRepository, times(2)).save(any(User.class)); // Se guarda 2 veces: sin token y con token
        verify(jwtService).generateToken(eq(validUser.getEmail()), eq(validUser.getId()));
        verify(userMapper).toResponse(validUser);
    }

    @Test
    void registerUser_WithExistingEmail_ShouldThrowEmailAlreadyExistsException() {
        // Arrange
        when(userRepository.existsByEmail(validRequest.getEmail())).thenReturn(true);

        // Act & Assert
        EmailAlreadyExistsException exception = assertThrows(
                EmailAlreadyExistsException.class,
                () -> userService.registerUser(validRequest));

        assertEquals("El correo ya esta registrado", exception.getMessage());
        verify(userRepository).existsByEmail(validRequest.getEmail());
        verify(userMapper, never()).toEntity(any());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUser_WithInvalidEmailFormat_ShouldThrowIllegalArgumentException() {
        // Arrange
        validRequest.setEmail("invalid-email");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.registerUser(validRequest));

        assertEquals("El correo debe tener un formato válido (ejemplo@dominio.com)", exception.getMessage());
        verify(userRepository, never()).existsByEmail(any());
    }

    @Test
    void registerUser_WithInvalidPasswordFormat_ShouldThrowIllegalArgumentException() {
        // Arrange
        validRequest.setPassword("weak");

        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.registerUser(validRequest));

        assertEquals(
                "La contraseña debe tener al menos 8 caracteres, incluir mayúscula, minúscula, número y carácter especial",
                exception.getMessage());
        verify(userRepository, never()).existsByEmail(any());
    }

    @Test
    void registerUser_WithNullRequest_ShouldThrowIllegalArgumentException() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.registerUser(null));

        assertEquals("La request no puede ser nula", exception.getMessage());
    }

    @Test
    void findUserByEmail_WithExistingEmail_ShouldReturnUserResponse() {
        // Arrange
        String email = "john.doe@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(validUser));
        when(userMapper.toResponse(validUser)).thenReturn(validResponse);

        // Act
        UserRegistrationResponse result = userService.findUserByEmail(email);

        // Assert
        assertNotNull(result);
        assertEquals(validResponse.getId(), result.getId());

        verify(userRepository).findByEmail(email);
        verify(userMapper).toResponse(validUser);
    }

    @Test
    void findUserByEmail_WithNonExistingEmail_ShouldThrowUserNotFoundException() {
        // Arrange
        String email = "nonexistent@example.com";
        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act & Assert
        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.findUserByEmail(email));

        assertEquals("Usuario no encontrado", exception.getMessage());
        verify(userRepository).findByEmail(email);
    }

    @Test
    void findUserById_WithExistingId_ShouldReturnUserResponse() {
        // Arrange
        String userId = UUID.randomUUID().toString();
        when(userRepository.findById(userId)).thenReturn(Optional.of(validUser));
        when(userMapper.toResponse(validUser)).thenReturn(validResponse);

        // Act
        UserRegistrationResponse result = userService.findUserById(userId);

        // Assert
        assertNotNull(result);
        assertEquals(validResponse.getId(), result.getId());

        verify(userRepository).findById(userId);
        verify(userMapper).toResponse(validUser);
    }

    @Test
    void findUserById_WithNonExistingId_ShouldThrowUserNotFoundException() {
        // Arrange
        String userId = UUID.randomUUID().toString();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.findUserById(userId));

        assertEquals("Usuario no encontrado", exception.getMessage());
        verify(userRepository).findById(userId);
    }

    @Test
    void emailExists_WithExistingEmail_ShouldReturnTrue() {
        // Arrange
        String email = "existing@example.com";
        when(userRepository.existsByEmail(email)).thenReturn(true);

        // Act
        boolean result = userService.emailExists(email);

        // Assert
        assertTrue(result);
        verify(userRepository).existsByEmail(email);
    }

    @Test
    void emailExists_WithNonExistingEmail_ShouldReturnFalse() {
        // Arrange
        String email = "nonexistent@example.com";
        when(userRepository.existsByEmail(email)).thenReturn(false);

        // Act
        boolean result = userService.emailExists(email);

        // Assert
        assertFalse(result);
        verify(userRepository).existsByEmail(email);
    }

    @Test
    void validateUserToken_WithValidToken_ShouldReturnTrue() {
        // Arrange
        String token = "valid-token";
        String email = "user@example.com";
        when(jwtService.validateToken(token, email)).thenReturn(true);

        // Act
        boolean result = userService.validateUserToken(token, email);

        // Assert
        assertTrue(result);
        verify(jwtService).validateToken(token, email);
    }

    @Test
    void validateUserToken_WithInvalidToken_ShouldReturnFalse() {
        // Arrange
        String token = "invalid-token";
        String email = "user@example.com";
        when(jwtService.validateToken(token, email)).thenReturn(false);

        // Act
        boolean result = userService.validateUserToken(token, email);

        // Assert
        assertFalse(result);
        verify(jwtService).validateToken(token, email);
    }

    @Test
    void findAllActiveUsers_ShouldReturnActiveUsers() {
        // Arrange
        List<User> users = Arrays.asList(validUser);
        when(userRepository.findByIsActiveTrue()).thenReturn(users);
        when(userMapper.toResponse(validUser)).thenReturn(validResponse);

        // Act
        List<UserRegistrationResponse> result = userService.findAllActiveUsers();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(validResponse.getId(), result.get(0).getId());

        verify(userRepository).findByIsActiveTrue();
        verify(userMapper).toResponse(validUser);
    }

    @Test
    void updateLastLogin_WithExistingUser_ShouldUpdateLastLogin() {
        // Arrange
        String userId = UUID.randomUUID().toString();
        when(userRepository.findById(userId)).thenReturn(Optional.of(validUser));
        when(userRepository.save(any(User.class))).thenReturn(validUser);

        // Act
        userService.updateLastLogin(userId);

        // Assert
        verify(userRepository).findById(userId);
        verify(userRepository).save(validUser);
    }

    @Test
    void updateLastLogin_WithNonExistingUser_ShouldThrowUserNotFoundException() {
        // Arrange
        String userId = UUID.randomUUID().toString();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> userService.updateLastLogin(userId));

        assertEquals("Usuario no encontrado", exception.getMessage());
        verify(userRepository).findById(userId);
        verify(userRepository, never()).save(any());
    }

    @Test
    void countActiveUsers_ShouldReturnCount() {
        // Arrange
        long expectedCount = 5L;
        when(userRepository.countActiveUsers()).thenReturn(expectedCount);

        // Act
        long result = userService.countActiveUsers();

        // Assert
        assertEquals(expectedCount, result);
        verify(userRepository).countActiveUsers();
    }

    @Test
    void deactivateUser_WithExistingUser_ShouldDeactivateUser() {
        // Arrange
        String userId = UUID.randomUUID().toString();
        when(userRepository.findById(userId)).thenReturn(Optional.of(validUser));
        when(userRepository.save(any(User.class))).thenReturn(validUser);

        // Act
        userService.deactivateUser(userId);

        // Assert
        verify(userRepository).findById(userId);
        verify(userRepository).save(validUser);
    }

    @Test
    void activateUser_WithExistingUser_ShouldActivateUser() {
        // Arrange
        String userId = UUID.randomUUID().toString();
        when(userRepository.findById(userId)).thenReturn(Optional.of(validUser));
        when(userRepository.save(any(User.class))).thenReturn(validUser);

        // Act
        userService.activateUser(userId);

        // Assert
        verify(userRepository).findById(userId);
        verify(userRepository).save(validUser);
    }
}