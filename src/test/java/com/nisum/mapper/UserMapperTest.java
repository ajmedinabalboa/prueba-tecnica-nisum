package com.nisum.mapper;

import com.nisum.dto.request.PhoneRequest;
import com.nisum.dto.request.UserRegistrationRequest;
import com.nisum.dto.response.PhoneResponse;
import com.nisum.dto.response.UserRegistrationResponse;
import com.nisum.entity.Phone;
import com.nisum.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests unitarios para UserMapper
 * Implementa patrón AAA (Arrange, Act, Assert)
 * Prueba las conversiones entre DTOs y entidades
 */
@ExtendWith(MockitoExtension.class)
class UserMapperTest {

    @InjectMocks
    private UserMapper userMapper;

    private UserRegistrationRequest validRequest;
    private User validUser;
    private PhoneRequest phoneRequest;
    private Phone phoneEntity;

    @BeforeEach
    void setUp() {
        // Arrange - Datos de prueba
        phoneRequest = PhoneRequest.builder()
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

        phoneEntity = Phone.builder()
                .id(1L)
                .number("1234567")
                .citycode("1")
                .countrycode("57")
                .build();

        validUser = User.builder()
                .id(UUID.randomUUID().toString())
                .name("John Doe")
                .email("john.doe@example.com")
                .password("encodedPassword")
                .phones(Arrays.asList(phoneEntity))
                .created(LocalDateTime.now())
                .modified(LocalDateTime.now())
                .lastLogin(LocalDateTime.now())
                .isActive(true)
                .build();
    }

    @Test
    void toEntity_WithValidRequest_ShouldReturnUserEntity() {
        // Act
        User result = userMapper.toEntity(validRequest);

        // Assert
        assertNotNull(result);
        assertEquals(validRequest.getName(), result.getName());
        assertEquals(validRequest.getEmail(), result.getEmail());
        assertEquals(validRequest.getPassword(), result.getPassword());

        assertNotNull(result.getPhones());
        assertEquals(1, result.getPhones().size());
        Phone resultPhone = result.getPhones().get(0);
        assertEquals(phoneRequest.getNumber(), resultPhone.getNumber());
        assertEquals(phoneRequest.getCitycode(), resultPhone.getCitycode());
        assertEquals(phoneRequest.getCountrycode(), resultPhone.getCountrycode());
    }

    @Test
    void toEntity_WithNullRequest_ShouldReturnNull() {
        // Act
        User result = userMapper.toEntity(null);

        // Assert
        assertNull(result);
    }

    @Test
    void toEntity_WithEmptyPhoneList_ShouldReturnUserWithEmptyPhones() {
        // Arrange
        validRequest.setPhones(Collections.emptyList());

        // Act
        User result = userMapper.toEntity(validRequest);

        // Assert
        assertNotNull(result);
        assertEquals(validRequest.getName(), result.getName());
        assertTrue(result.getPhones().isEmpty());
    }

    @Test
    void toEntity_WithNullPhoneList_ShouldReturnUserWithNullPhones() {
        // Arrange
        validRequest.setPhones(null);

        // Act
        User result = userMapper.toEntity(validRequest);

        // Assert
        assertNotNull(result);
        assertEquals(validRequest.getName(), result.getName());
        assertNull(result.getPhones());
    }

    @Test
    void toResponse_WithValidUser_ShouldReturnUserRegistrationResponse() {
        // Act
        UserRegistrationResponse result = userMapper.toResponse(validUser);

        // Assert
        assertNotNull(result);
        assertEquals(validUser.getId(), result.getId());
        assertEquals(validUser.getCreated(), result.getCreated());
        assertEquals(validUser.getModified(), result.getModified());
        assertEquals(validUser.getLastLogin(), result.getLastLogin());
        assertEquals(validUser.getIsActive(), result.getIsActive());

        assertNotNull(result.getPhones());
        assertEquals(1, result.getPhones().size());
        PhoneResponse resultPhone = result.getPhones().get(0);
        assertEquals(phoneEntity.getNumber(), resultPhone.getNumber());
        assertEquals(phoneEntity.getCitycode(), resultPhone.getCitycode());
        assertEquals(phoneEntity.getCountrycode(), resultPhone.getCountrycode());
    }

    @Test
    void toResponse_WithNullUser_ShouldReturnNull() {
        // Act
        UserRegistrationResponse result = userMapper.toResponse(null);

        // Assert
        assertNull(result);
    }

    @Test
    void toResponse_WithUserWithoutPhones_ShouldReturnResponseWithEmptyPhones() {
        // Arrange
        validUser.setPhones(Collections.emptyList());

        // Act
        UserRegistrationResponse result = userMapper.toResponse(validUser);

        // Assert
        assertNotNull(result);
        assertEquals(validUser.getId(), result.getId());
        assertTrue(result.getPhones().isEmpty());
    }

    @Test
    void toResponse_WithUserWithNullPhones_ShouldReturnResponseWithNullPhones() {
        // Arrange
        validUser.setPhones(null);

        // Act
        UserRegistrationResponse result = userMapper.toResponse(validUser);

        // Assert
        assertNotNull(result);
        assertEquals(validUser.getId(), result.getId());
        assertNull(result.getPhones());
    }

    @Test
    void phoneRequestToEntity_WithValidPhoneRequest_ShouldReturnPhoneEntity() {
        // Act
        Phone result = userMapper.phoneRequestToEntity(phoneRequest);

        // Assert
        assertNotNull(result);
        assertEquals(phoneRequest.getNumber(), result.getNumber());
        assertEquals(phoneRequest.getCitycode(), result.getCitycode());
        assertEquals(phoneRequest.getCountrycode(), result.getCountrycode());
    }

    @Test
    void phoneRequestToEntity_WithNullPhoneRequest_ShouldReturnNull() {
        // Act
        Phone result = userMapper.phoneRequestToEntity(null);

        // Assert
        assertNull(result);
    }

    @Test
    void phoneEntityToResponse_WithValidPhoneEntity_ShouldReturnPhoneResponse() {
        // Act
        PhoneResponse result = userMapper.phoneEntityToResponse(phoneEntity);

        // Assert
        assertNotNull(result);
        assertEquals(phoneEntity.getNumber(), result.getNumber());
        assertEquals(phoneEntity.getCitycode(), result.getCitycode());
        assertEquals(phoneEntity.getCountrycode(), result.getCountrycode());
    }

    @Test
    void phoneEntityToResponse_WithNullPhoneEntity_ShouldReturnNull() {
        // Act
        PhoneResponse result = userMapper.phoneEntityToResponse(null);

        // Assert
        assertNull(result);
    }

    @Test
    void toResponseWithMultipleUsers_ShouldMapEachUserIndependently() {
        // Arrange
        User secondUser = User.builder()
                .id(UUID.randomUUID().toString())
                .name("Jane Doe")
                .email("jane.doe@example.com")
                .password("password")
                .phones(Collections.emptyList())
                .created(LocalDateTime.now())
                .modified(LocalDateTime.now())
                .lastLogin(LocalDateTime.now())
                .isActive(true)
                .build();

        // Act
        UserRegistrationResponse firstResult = userMapper.toResponse(validUser);
        UserRegistrationResponse secondResult = userMapper.toResponse(secondUser);

        // Assert
        assertNotNull(firstResult);
        assertNotNull(secondResult);

        assertEquals(validUser.getId(), firstResult.getId());
        assertEquals(validUser.getName(), firstResult.getName());
        assertEquals(1, firstResult.getPhones().size());

        assertEquals(secondUser.getId(), secondResult.getId());
        assertEquals(secondUser.getName(), secondResult.getName());
        assertTrue(secondResult.getPhones().isEmpty());
    }

    @Test
    void toEntity_WithMultiplePhones_ShouldMapAllPhones() {
        // Arrange
        PhoneRequest secondPhone = PhoneRequest.builder()
                .number("7654321")
                .citycode("2")
                .countrycode("57")
                .build();

        validRequest.setPhones(Arrays.asList(phoneRequest, secondPhone));

        // Act
        User result = userMapper.toEntity(validRequest);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getPhones().size());

        Phone firstPhone = result.getPhones().get(0);
        assertEquals(phoneRequest.getNumber(), firstPhone.getNumber());

        Phone mappedSecondPhone = result.getPhones().get(1);
        assertEquals(secondPhone.getNumber(), mappedSecondPhone.getNumber());
        assertEquals(secondPhone.getCitycode(), mappedSecondPhone.getCitycode());
    }

    @Test
    void toResponse_WithMultiplePhones_ShouldMapAllPhones() {
        // Arrange
        Phone secondPhone = Phone.builder()
                .id(2L)
                .number("7654321")
                .citycode("2")
                .countrycode("57")
                .build();

        validUser.setPhones(Arrays.asList(phoneEntity, secondPhone));

        // Act
        UserRegistrationResponse result = userMapper.toResponse(validUser);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.getPhones().size());

        PhoneResponse firstPhoneResponse = result.getPhones().get(0);
        assertEquals(phoneEntity.getNumber(), firstPhoneResponse.getNumber());

        PhoneResponse secondPhoneResponse = result.getPhones().get(1);
        assertEquals(secondPhone.getNumber(), secondPhoneResponse.getNumber());
        assertEquals(secondPhone.getCitycode(), secondPhoneResponse.getCitycode());
    }
}