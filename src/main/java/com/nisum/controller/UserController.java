package com.nisum.controller;

import com.nisum.dto.request.UserRegistrationRequest;
import com.nisum.dto.response.ErrorResponse;
import com.nisum.dto.response.UserRegistrationResponse;
import com.nisum.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controlador REST para operaciones de usuarios
 * Implementa patrón Controller para manejo de requests HTTP
 * Implementa patrón Strategy para manejo de respuestas
 */
@RestController
@RequestMapping("/users")
@Tag(name = "Users", description = "API de gestión de usuarios")
@CrossOrigin(origins = "*")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Endpoint para registro de usuarios
     * Patrón Template Method para proceso de registro
     */
    @Operation(summary = "Registrar nuevo usuario", description = "Crea un nuevo usuario en el sistema con validaciones de email y contraseña")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserRegistrationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos en la request", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "El correo ya está registrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRegistrationRequest request) {
        try {
            logger.info("Iniciando registro de usuario con email: {}", request.getEmail());

            UserRegistrationResponse response = userService.registerUser(request);

            logger.info("Usuario registrado exitosamente con ID: {}", response.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);

        } catch (Exception e) {
            logger.error("Error al registrar usuario: {}", e.getMessage(), e);

            // El manejo específico de errores se realiza en el GlobalExceptionHandler
            throw e;
        }
    }

    /**
     * Endpoint para buscar usuario por email
     */
    @Operation(summary = "Buscar usuario por email", description = "Busca un usuario específico por su dirección de correo electrónico")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserRegistrationResponse.class))),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/email/{email}")
    public ResponseEntity<?> getUserByEmail(@PathVariable String email) {
        try {
            logger.info("Buscando usuario por email: {}", email);

            UserRegistrationResponse response = userService.findUserByEmail(email);

            logger.info("Usuario encontrado con ID: {}", response.getId());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error al buscar usuario por email: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Endpoint para buscar usuario por ID
     */
    @Operation(summary = "Buscar usuario por ID", description = "Busca un usuario específico por su identificador único")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuario encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserRegistrationResponse.class))),
            @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable String id) {
        try {
            logger.info("Buscando usuario por ID: {}", id);

            UserRegistrationResponse response = userService.findUserById(id);

            logger.info("Usuario encontrado: {}", response.getEmail());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            logger.error("Error al buscar usuario por ID: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Endpoint para listar todos los usuarios activos
     */
    @Operation(summary = "Listar usuarios activos", description = "Obtiene la lista de todos los usuarios activos en el sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de usuarios activos", content = @Content(mediaType = "application/json"))
    })
    @GetMapping
    public ResponseEntity<List<UserRegistrationResponse>> getAllActiveUsers() {
        try {
            logger.info("Obteniendo lista de usuarios activos");

            List<UserRegistrationResponse> users = userService.findAllActiveUsers();

            logger.info("Se encontraron {} usuarios activos", users.size());
            return ResponseEntity.ok(users);

        } catch (Exception e) {
            logger.error("Error al obtener usuarios activos: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Endpoint de health check
     */
    @Operation(summary = "Health check", description = "Verifica el estado de la API")
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("API de usuarios funcionando correctamente");
    }

    /**
     * Endpoint para obtener estadísticas básicas
     */
    @Operation(summary = "Obtener estadísticas", description = "Obtiene estadísticas básicas del sistema")
    @GetMapping("/stats")
    public ResponseEntity<?> getStats() {
        try {
            long activeUsers = userService.countActiveUsers();

            return ResponseEntity.ok(new StatsResponse(activeUsers));

        } catch (Exception e) {
            logger.error("Error al obtener estadísticas: {}", e.getMessage(), e);
            throw e;
        }
    }

    /**
     * Clase interna para respuesta de estadísticas
     */
    public static class StatsResponse {
        private final long activeUsers;

        public StatsResponse(long activeUsers) {
            this.activeUsers = activeUsers;
        }

        public long getActiveUsers() {
            return activeUsers;
        }
    }
}