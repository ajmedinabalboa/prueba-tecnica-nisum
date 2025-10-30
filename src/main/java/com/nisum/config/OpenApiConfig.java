package com.nisum.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuración de OpenAPI/Swagger para documentación de la API
 * Implementa patrón Configuration para documentación centralizada
 */
@Configuration
public class OpenApiConfig {

        @Value("${server.port:8080}")
        private String serverPort;

        @Value("${server.servlet.context-path:/api}")
        private String contextPath;

        @Bean
        public OpenAPI customOpenAPI() {
                return new OpenAPI()
                                .info(apiInfo())
                                .servers(List.of(
                                                new Server()
                                                                .url("http://localhost:" + serverPort + contextPath)
                                                                .description("Servidor de desarrollo")));
        }

        private Info apiInfo() {
                return new Info()
                                .title("API RESTful de Creación de Usuarios - Nisum")
                                .description("""
                                                API RESTful para la creación y gestión de usuarios.

                                                **Características principales:**
                                                - Registro de usuarios con validaciones personalizadas
                                                - Autenticación JWT
                                                - Validación de email con expresión regular configurable
                                                - Validación de contraseña con expresión regular configurable
                                                - Base de datos H2 en memoria
                                                - Documentación completa con Swagger

                                                **Formato de respuestas:**
                                                - Éxito: Objeto con datos del usuario
                                                - Error: `{"mensaje": "descripción del error"}`

                                                **Validaciones implementadas:**
                                                - Email: formato aaaaaaa@dominio.cl
                                                - Contraseña: mínimo 8 caracteres, mayúscula, minúscula, número y carácter especial
                                                - Teléfonos: al menos uno requerido
                                                """)
                                .version("1.0.0")
                                .contact(new Contact()
                                                .name("Alvaro Javier Medina Balboa")
                                                .email("alvaro.medina.developer@gmail.com")
                                                .url("https://github.com/ajmedinabalboa?tab=repositories"))
                                .license(new License()
                                                .name("MIT License")
                                                .url("https://opensource.org/licenses/MIT"));
        }
}