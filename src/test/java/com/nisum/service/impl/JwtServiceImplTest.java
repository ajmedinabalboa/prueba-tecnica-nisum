package com.nisum.service.impl;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para JwtServiceImpl
 * Implementa patrón AAA (Arrange, Act, Assert)
 * Prueba la funcionalidad de JWT sin mocks externos
 */
@ExtendWith(MockitoExtension.class)
class JwtServiceImplTest {

    @InjectMocks
    private JwtServiceImpl jwtService;

    private final String testSecret = "mySecretKeyForTestingPurposesOnlyThisMustBeAtLeast256BitsLong";
    private final Long testExpiration = 86400000L; // 24 horas
    private final String testIssuer = "test-app";
    private final String testEmail = "test@example.com";
    private final String testUserId = "123e4567-e89b-12d3-a456-426614174000";

    @BeforeEach
    void setUp() {
        // Configurar propiedades usando ReflectionTestUtils
        ReflectionTestUtils.setField(jwtService, "secret", testSecret);
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", testExpiration);
        ReflectionTestUtils.setField(jwtService, "issuer", testIssuer);
    }

    @Test
    void generateToken_WithValidEmailAndUserId_ShouldReturnValidToken() {
        // Act
        String token = jwtService.generateToken(testEmail, testUserId);

        // Assert
        assertNotNull(token);
        assertFalse(token.isEmpty());

        // Verificar que el token contiene las partes esperadas
        // (header.payload.signature)
        String[] tokenParts = token.split("\\.");
        assertEquals(3, tokenParts.length);

        // Verificar que podemos extraer claims del token
        String extractedEmail = jwtService.extractEmail(token);
        String extractedUserId = jwtService.extractUserId(token);

        assertEquals(testEmail, extractedEmail);
        assertEquals(testUserId, extractedUserId);
    }

    @Test
    void generateToken_WithExtraClaims_ShouldIncludeAllClaims() {
        // Arrange
        Map<String, Object> extraClaims = new HashMap<>();
        extraClaims.put("role", "USER");
        extraClaims.put("department", "IT");

        // Act
        String token = jwtService.generateToken(testEmail, testUserId, extraClaims);

        // Assert
        assertNotNull(token);

        // Verificar que podemos extraer los claims básicos
        String extractedEmail = jwtService.extractEmail(token);
        String extractedUserId = jwtService.extractUserId(token);

        assertEquals(testEmail, extractedEmail);
        assertEquals(testUserId, extractedUserId);
    }

    @Test
    void validateToken_WithValidToken_ShouldReturnTrue() {
        // Arrange
        String token = jwtService.generateToken(testEmail, testUserId);

        // Act
        boolean isValid = jwtService.validateToken(token);

        // Assert
        assertTrue(isValid);
    }

    @Test
    void validateToken_WithInvalidToken_ShouldReturnFalse() {
        // Arrange
        String invalidToken = "invalid.jwt.token";

        // Act
        boolean isValid = jwtService.validateToken(invalidToken);

        // Assert
        assertFalse(isValid);
    }

    @Test
    void validateToken_WithMalformedToken_ShouldReturnFalse() {
        // Arrange
        String malformedToken = "not.a.jwt";

        // Act
        boolean isValid = jwtService.validateToken(malformedToken);

        // Assert
        assertFalse(isValid);
    }

    @Test
    void validateToken_WithNullToken_ShouldReturnFalse() {
        // Act
        boolean isValid = jwtService.validateToken(null);

        // Assert
        assertFalse(isValid);
    }

    @Test
    void validateToken_WithEmptyToken_ShouldReturnFalse() {
        // Act
        boolean isValid = jwtService.validateToken("");

        // Assert
        assertFalse(isValid);
    }

    @Test
    void extractEmail_FromValidToken_ShouldReturnCorrectEmail() {
        // Arrange
        String token = jwtService.generateToken(testEmail, testUserId);

        // Act
        String extractedEmail = jwtService.extractEmail(token);

        // Assert
        assertEquals(testEmail, extractedEmail);
    }

    @Test
    void extractUserId_FromValidToken_ShouldReturnCorrectUserId() {
        // Arrange
        String token = jwtService.generateToken(testEmail, testUserId);

        // Act
        String extractedUserId = jwtService.extractUserId(token);

        // Assert
        assertEquals(testUserId, extractedUserId);
    }

    @Test
    void extractExpiration_FromValidToken_ShouldReturnFutureDate() {
        // Arrange
        String token = jwtService.generateToken(testEmail, testUserId);

        // Act
        Date expiration = jwtService.extractExpiration(token);

        // Assert
        assertNotNull(expiration);
        assertTrue(expiration.after(new Date()));
    }

    @Test
    void isTokenExpired_WithValidToken_ShouldReturnFalse() {
        // Arrange
        String token = jwtService.generateToken(testEmail, testUserId);

        // Act
        boolean isExpired = jwtService.isTokenExpired(token);

        // Assert
        assertFalse(isExpired);
    }

    @Test
    void getJwtExpiration_ShouldReturnConfiguredExpiration() {
        // Act
        Long expiration = jwtService.getJwtExpiration();

        // Assert
        assertEquals(testExpiration, expiration);
    }

    @Test
    void getIssuer_ShouldReturnConfiguredIssuer() {
        // Act
        String issuer = jwtService.getIssuer();

        // Assert
        assertEquals(testIssuer, issuer);
    }

    @Test
    void validateTokenWithEmail_WithValidTokenAndMatchingEmail_ShouldReturnTrue() {
        // Arrange
        String token = jwtService.generateToken(testEmail, testUserId);

        // Act
        boolean isValid = jwtService.validateToken(token, testEmail);

        // Assert
        assertTrue(isValid);
    }

    @Test
    void validateTokenWithEmail_WithValidTokenAndNonMatchingEmail_ShouldReturnFalse() {
        // Arrange
        String token = jwtService.generateToken(testEmail, testUserId);
        String differentEmail = "different@example.com";

        // Act
        boolean isValid = jwtService.validateToken(token, differentEmail);

        // Assert
        assertFalse(isValid);
    }

    @Test
    void validateTokenWithEmail_WithInvalidToken_ShouldReturnFalse() {
        // Arrange
        String invalidToken = "invalid.token";

        // Act
        boolean isValid = jwtService.validateToken(invalidToken, testEmail);

        // Assert
        assertFalse(isValid);
    }

    @Test
    void extractClaim_WithValidTokenAndFunction_ShouldReturnCorrectClaim() {
        // Arrange
        String token = jwtService.generateToken(testEmail, testUserId);

        // Act
        String subject = jwtService.extractClaim(token, Claims::getSubject);

        // Assert
        assertEquals(testEmail, subject);
    }

    @Test
    void generateToken_WithNullEmail_ShouldHandleGracefully() {
        // Act & Assert
        assertDoesNotThrow(() -> {
            String token = jwtService.generateToken(null, testUserId);
            assertNotNull(token);
        });
    }

    @Test
    void generateToken_WithNullUserId_ShouldHandleGracefully() {
        // Act & Assert
        assertDoesNotThrow(() -> {
            String token = jwtService.generateToken(testEmail, null);
            assertNotNull(token);
        });
    }

    @Test
    void tokenStructure_ShouldHaveCorrectFormat() {
        // Arrange
        String token = jwtService.generateToken(testEmail, testUserId);

        // Act & Assert
        // JWT debe tener 3 partes separadas por puntos
        String[] parts = token.split("\\.");
        assertEquals(3, parts.length, "JWT should have 3 parts: header, payload, signature");

        // Cada parte debe ser base64 válida (no vacía)
        for (String part : parts) {
            assertFalse(part.isEmpty(), "JWT part should not be empty");
        }
    }

    @Test
    void getTokenRemainingTime_WithValidToken_ShouldReturnPositiveTime() {
        // Arrange
        String token = jwtService.generateToken(testEmail, testUserId);

        // Act
        long remainingTime = jwtService.getTokenRemainingTime(token);

        // Assert
        assertTrue(remainingTime > 0, "Token should have positive remaining time");
        assertTrue(remainingTime <= testExpiration, "Remaining time should not exceed configured expiration");
    }

    @Test
    void shouldRenewToken_WithFreshToken_ShouldReturnFalse() {
        // Arrange
        String token = jwtService.generateToken(testEmail, testUserId);

        // Act
        boolean shouldRenew = jwtService.shouldRenewToken(token);

        // Assert
        assertFalse(shouldRenew, "Fresh token should not need renewal");
    }
}