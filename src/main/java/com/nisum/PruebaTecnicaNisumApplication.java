package com.nisum;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Clase principal de la aplicación Spring Boot
 * Implementa patrón Application para punto de entrada
 */
@SpringBootApplication
@EnableJpaRepositories
@EnableTransactionManagement
public class PruebaTecnicaNisumApplication {

    public static void main(String[] args) {
        SpringApplication.run(PruebaTecnicaNisumApplication.class, args);
    }
}