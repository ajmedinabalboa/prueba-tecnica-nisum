package com.nisum.controller;

import com.nisum.dto.response.ErrorResponse;
import com.nisum.exception.EmailAlreadyExistsException;
import com.nisum.exception.UserNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Tests unitarios para GlobalExceptionHandler
 * Implementa patrón AAA (Arrange, Act, Assert)
 * Prueba el manejo centralizado de excepciones
 */
@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    @Mock
    private WebRequest webRequest;

    @Mock
    private MethodArgumentNotValidException methodArgumentNotValidException;

    @Mock
    private BindingResult bindingResult;

    @BeforeEach
    void setUp() {
        // Setup común para todos los tests
    }

    @Test
    void handleEmailAlreadyExists_ShouldReturnConflictStatus() {
        // Arrange
        String errorMessage = "El correo ya registrado";
        EmailAlreadyExistsException exception = new EmailAlreadyExistsException(errorMessage);

        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleEmailAlreadyExists(exception, webRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());

        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals("El correo ya esta registrado", errorResponse.getMensaje());
    }

    @Test
    void handleUserNotFound_ShouldReturnNotFoundStatus() {
        // Arrange
        String errorMessage = "Usuario no encontrado con email: user@example.com";
        UserNotFoundException exception = new UserNotFoundException(errorMessage);

        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleUserNotFound(exception, webRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());

        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals("Usuario no encontrado", errorResponse.getMensaje());
    }

    @Test
    void handleValidationErrors_ShouldReturnBadRequestStatus() {
        // Arrange
        FieldError fieldError = new FieldError("userRegistrationRequest", "email", "Email no válido");
        when(methodArgumentNotValidException.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getAllErrors()).thenReturn(Collections.singletonList(fieldError));

        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler
                .handleValidationErrors(methodArgumentNotValidException, webRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals("Email no válido", errorResponse.getMensaje());
    }

    @Test
    void handleIllegalArgumentException_ShouldReturnBadRequestStatus() {
        // Arrange
        String errorMessage = "El formato del correo no es válido";
        IllegalArgumentException exception = new IllegalArgumentException(errorMessage);

        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalArgument(exception, webRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals(errorMessage, errorResponse.getMensaje());
    }

    @Test
    void handleGenericException_ShouldReturnInternalServerErrorStatus() {
        // Arrange
        String errorMessage = "Error interno del servidor";
        Exception exception = new Exception(errorMessage);

        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleGenericException(exception, webRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());

        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertEquals("Error interno del servidor", errorResponse.getMensaje());
    }

    @Test
    void handleRuntimeException_ShouldReturnBadRequestStatus() {
        // Arrange
        String errorMessage = "Error de tiempo de ejecución";
        RuntimeException exception = new RuntimeException(errorMessage);

        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleRuntimeException(exception, webRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());

        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertTrue(errorResponse.getMensaje().contains("Error en la operación"));
    }

    @Test
    void handleEmailAlreadyExists_WithNullException_ShouldHandleGracefully() {
        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleEmailAlreadyExists(
                new EmailAlreadyExistsException(null), webRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void handleUserNotFound_WithEmptyMessage_ShouldHandleGracefully() {
        // Arrange
        UserNotFoundException exception = new UserNotFoundException("");

        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleUserNotFound(exception, webRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    @Test
    void handleMethodNotSupported_ShouldReturnMethodNotAllowedStatus() {
        // Arrange
        org.springframework.web.HttpRequestMethodNotSupportedException exception = new org.springframework.web.HttpRequestMethodNotSupportedException(
                "DELETE");

        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleMethodNotSupported(exception, webRequest);

        // Assert
        assertNotNull(response);
        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, response.getStatusCode());

        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertTrue(errorResponse.getMensaje().contains("DELETE"));
    }

    @Test
    void errorResponse_ShouldHaveCorrectStructure() {
        // Arrange
        EmailAlreadyExistsException exception = new EmailAlreadyExistsException("Test message");

        // Act
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleEmailAlreadyExists(exception, webRequest);

        // Assert
        ErrorResponse errorResponse = response.getBody();
        assertNotNull(errorResponse);
        assertNotNull(errorResponse.getMensaje());
        assertNotNull(errorResponse.getMensaje());
    }
}