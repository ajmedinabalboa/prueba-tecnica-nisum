package com.nisum.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para EmailAlreadyExistsException
 * Implementa patrón AAA (Arrange, Act, Assert)
 */
class EmailAlreadyExistsExceptionTest {

    @Test
    void constructor_WithMessage_ShouldSetMessage() {
        // Arrange
        String expectedMessage = "El correo ya registrado";

        // Act
        EmailAlreadyExistsException exception = new EmailAlreadyExistsException(expectedMessage);

        // Assert
        assertEquals(expectedMessage, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    void constructor_WithEmptyMessage_ShouldSetEmptyMessage() {
        // Arrange
        String expectedMessage = "";

        // Act
        EmailAlreadyExistsException exception = new EmailAlreadyExistsException(expectedMessage);

        // Assert
        assertEquals(expectedMessage, exception.getMessage());
    }

    @Test
    void constructor_WithNullMessage_ShouldSetNullMessage() {
        // Act
        EmailAlreadyExistsException exception = new EmailAlreadyExistsException(null);

        // Assert
        assertNull(exception.getMessage());
    }

    @Test
    void exception_ShouldBeInstanceOfRuntimeException() {
        // Act
        EmailAlreadyExistsException exception = new EmailAlreadyExistsException("test message");

        // Assert
        assertInstanceOf(RuntimeException.class, exception);
    }

    @Test
    void exception_ShouldBeThrowable() {
        // Arrange
        String message = "Test exception message";

        // Act & Assert
        assertThrows(EmailAlreadyExistsException.class, () -> {
            throw new EmailAlreadyExistsException(message);
        });
    }

    @Test
    void toString_ShouldContainClassName() {
        // Arrange
        String message = "Test message";
        EmailAlreadyExistsException exception = new EmailAlreadyExistsException(message);

        // Act
        String result = exception.toString();

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("EmailAlreadyExistsException"));
        assertTrue(result.contains(message));
    }
}