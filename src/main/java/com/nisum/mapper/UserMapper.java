package com.nisum.mapper;

import com.nisum.dto.request.PhoneRequest;
import com.nisum.dto.request.UserRegistrationRequest;
import com.nisum.dto.response.PhoneResponse;
import com.nisum.dto.response.UserRegistrationResponse;
import com.nisum.entity.Phone;
import com.nisum.entity.User;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Mapper para conversión entre entidades y DTOs
 * Implementa patrón Mapper/Converter para separación de responsabilidades
 */
@Component
public class UserMapper {

    /**
     * Convierte UserRegistrationRequest a entidad User
     * Patrón Factory Method
     */
    public User toEntity(UserRegistrationRequest request) {
        if (request == null) {
            return null;
        }

        List<Phone> phones = request.getPhones() != null
                ? request.getPhones().stream()
                        .map(this::phoneRequestToEntity)
                        .collect(Collectors.toList())
                : null;

        return User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(request.getPassword())
                .phones(phones)
                .build();
    }

    /**
     * Convierte entidad User a UserRegistrationResponse
     * Patrón Factory Method
     */
    public UserRegistrationResponse toResponse(User user) {
        if (user == null) {
            return null;
        }

        List<PhoneResponse> phoneResponses = user.getPhones() != null
                ? user.getPhones().stream()
                        .map(this::phoneEntityToResponse)
                        .collect(Collectors.toList())
                : null;

        return UserRegistrationResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .created(user.getCreated())
                .modified(user.getModified())
                .lastLogin(user.getLastLogin())
                .token(user.getToken())
                .isActive(user.getIsActive())
                .phones(phoneResponses)
                .build();
    }

    /**
     * Convierte PhoneRequest a entidad Phone
     */
    public Phone phoneRequestToEntity(PhoneRequest request) {
        if (request == null) {
            return null;
        }

        return Phone.builder()
                .number(request.getNumber())
                .citycode(request.getCitycode())
                .countrycode(request.getCountrycode())
                .build();
    }

    /**
     * Convierte entidad Phone a PhoneResponse
     */
    public PhoneResponse phoneEntityToResponse(Phone phone) {
        if (phone == null) {
            return null;
        }

        return PhoneResponse.builder()
                .id(phone.getId())
                .number(phone.getNumber())
                .citycode(phone.getCitycode())
                .countrycode(phone.getCountrycode())
                .build();
    }

    /**
     * Actualiza una entidad User existente con datos de UserRegistrationRequest
     * Patrón Strategy para actualización parcial
     */
    public void updateEntity(User existingUser, UserRegistrationRequest request) {
        if (existingUser == null || request == null) {
            return;
        }

        if (request.getName() != null) {
            existingUser.setName(request.getName());
        }

        if (request.getEmail() != null) {
            existingUser.setEmail(request.getEmail());
        }

        if (request.getPassword() != null) {
            existingUser.setPassword(request.getPassword());
        }

        if (request.getPhones() != null) {
            List<Phone> newPhones = request.getPhones().stream()
                    .map(this::phoneRequestToEntity)
                    .peek(phone -> phone.setUser(existingUser))
                    .collect(Collectors.toList());
            existingUser.setPhones(newPhones);
        }
    }

    /**
     * Convierte lista de PhoneRequest a lista de entidades Phone
     */
    public List<Phone> phoneRequestListToEntityList(List<PhoneRequest> requests) {
        if (requests == null) {
            return null;
        }

        return requests.stream()
                .map(this::phoneRequestToEntity)
                .collect(Collectors.toList());
    }

    /**
     * Convierte lista de entidades Phone a lista de PhoneResponse
     */
    public List<PhoneResponse> phoneEntityListToResponseList(List<Phone> phones) {
        if (phones == null) {
            return null;
        }

        return phones.stream()
                .map(this::phoneEntityToResponse)
                .collect(Collectors.toList());
    }
}