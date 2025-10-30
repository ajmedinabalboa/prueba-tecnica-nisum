package com.nisum.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para UserNotFoundException
 * Implementa patrón AAA (Arrange, Act, Assert)
 */
class UserNotFoundExceptionTest {

    @Test
    void constructor_WithMessage_ShouldSetMessage() {
        // Arrange
        String expectedMessage = "Usuario no encontrado";

        // Act
        UserNotFoundException exception = new UserNotFoundException(expectedMessage);

        // Assert
        assertEquals(expectedMessage, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void constructor_WithEmptyMessage_ShouldSetEmptyMessage() {
        // Arrange
        String expectedMessage = "";

        // Act
        UserNotFoundException exception = new UserNotFoundException(expectedMessage);

        // Assert
        assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void constructor_WithNullMessage_ShouldSetNullMessage() {
        // Act
        UserNotFoundException exception = new UserNotFoundException(null);

        // Assert
        assertNull(exception.getMessage());
    }

    @Test
    void exception_ShouldBeInstanceOfRuntimeException() {
        // Act
        UserNotFoundException exception = new UserNotFoundException("test message");

        // Assert
        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void exception_ShouldBeThrowable() {
        // Arrange
        String message = "Test exception message";

        // Act & Assert
        assertThrows(UserNotFoundException.class, () -> {
            throw new UserNotFoundException(message);
        });
    }

    @Test
    void toString_ShouldContainClassName() {
        // Arrange
        String message = "Test message";
        UserNotFoundException exception = new UserNotFoundException(message);

        // Act
        String result = exception.toString();

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("UserNotFoundException"));
        assertTrue(result.contains(message));
    }

    @Test
    void exception_WithSpecificUserNotFoundMessage_ShouldFormatCorrectly() {
        // Arrange
        String email = "user@example.com";
        String expectedMessage = "Usuario no encontrado con email: " + email;

        // Act
        UserNotFoundException exception = new UserNotFoundException(expectedMessage);

        // Assert
        assertEquals(expectedMessage, exception.getMessage());
        assertTrue(exception.getMessage().contains(email));
    }
}