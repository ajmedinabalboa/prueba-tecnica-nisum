# API RESTful de Creación de Usuarios - Nisum

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-green)
![Maven](https://img.shields.io/badge/Maven-3.9+-blue)
![H2](https://img.shields.io/badge/H2-Database-lightblue)
![JWT](https://img.shields.io/badge/JWT-Security-red)

## 📋 Descripción

API RESTful desarrollada en Spring Boot para la creación y gestión de usuarios con las siguientes características:

- ✅ Registro de usuarios con validaciones personalizadas
- 🔐 Autenticación JWT 
- 📧 Validación de email con expresión regular configurable
- 🔒 Validación de contraseña con expresión regular configurable
- 🗄️ Base de datos H2 en memoria
- 📚 Documentación completa con Swagger/OpenAPI
- 🧪 Suite completa de tests unitarios e integración
- 🏗️ Arquitectura basada en patrones de diseño

## 🚀 Características Principales

### Funcionalidades Implementadas

1. **Registro de Usuario**
   - Endpoint: `POST /api/users/register`
   - Validación de email único
   - Encriptación de contraseña con BCrypt
   - Generación automática de JWT
   - Validaciones configurables por regex

2. **Validaciones**
   - **Email**: Formato `aaaaaaa@dominio.cl` (configurable)
   - **Contraseña**: Mínimo 8 caracteres, mayúscula, minúscula, número y carácter especial (configurable)
   - **Teléfonos**: Al menos uno requerido con validación de formato

3. **Respuestas JSON**
   - Formato estándar para errores: `{"mensaje": "descripción del error"}`
   - Respuesta exitosa incluye: id, created, modified, lastLogin, token, isActive

4. **Tecnologías**
   - Java 21
   - Spring Boot 3.2.0
   - Spring Security
   - Spring Data JPA
   - H2 Database
   - JWT (io.jsonwebtoken)
   - Swagger/OpenAPI 3
   - Maven
   - JUnit 5 + Mockito

## 🛠️ Instalación y Ejecución

### Prerrequisitos

- Java 21 o superior
- Maven 3.9 o superior
- Git (opcional)

### Pasos para ejecutar

1. **Clonar el repositorio** (o descargar el proyecto)
   ```bash
   git clone <repository-url>
   cd prueba-tecnica-nisum
   ```

2. **Compilar el proyecto**
   ```bash
   mvn clean compile
   ```

3. **Ejecutar tests**
   ```bash
   mvn test
   ```

4. **Ejecutar la aplicación**
   ```bash
   mvn spring-boot:run
   ```

5. **Acceder a la aplicación**
   - API Base URL: `http://localhost:8080/api`
   - Swagger UI: `http://localhost:8080/api/swagger-ui.html`
   - H2 Console: `http://localhost:8080/api/h2-console`

## 📖 Uso de la API

### Registro de Usuario

**Endpoint:** `POST /api/users/register`

**Request Body:**
```json
{
    "name": "Juan Rodriguez",
    "email": "juan1234@rodriguez.org",
    "password": "Hunter123!",
    "phones": [
        {
            "number": "1234567",
            "citycode": "1",
            "contrycode": "57"
        }
    ]
}
```

**Response Exitosa (201 Created):**
```json
{
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "name": "Juan Rodriguez",
    "email": "juan1234@rodriguez.org",
    "created": "2023-12-07T10:30:45.123",
    "modified": "2023-12-07T10:30:45.123",
    "lastLogin": "2023-12-07T10:30:45.123",
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "isActive": true,
    "phones": [
        {
            "id": 1,
            "number": "1234567",
            "citycode": "1",
            "countrycode": "57"
        }
    ]
}
```

**Response de Error (409 Conflict):**
```json
{
    "mensaje": "El correo ya esta registrado"
}
```

### Otros Endpoints

- `GET /api/users/{id}` - Obtener usuario por ID
- `GET /api/users/email/{email}` - Obtener usuario por email
- `GET /api/users` - Listar usuarios activos
- `GET /api/users/stats` - Estadísticas del sistema
- `GET /api/users/health` - Health check

## 🧪 Testing

### Ejecutar Tests

```bash
# Todos los tests
mvn test

# Tests específicos
mvn test -Dtest=UserServiceTest
mvn test -Dtest=UserControllerTest
mvn test -Dtest=UserRegistrationIntegrationTest

# Con reporte de cobertura
mvn test jacoco:report
```

### Cobertura de Tests

- **Tests Unitarios**: UserService, UserController, DTOs, Mappers
- **Tests de Integración**: Flujo completo de registro
- **Tests de Validación**: Todas las reglas de negocio
- **Tests de Excepciones**: Manejo de errores

## ⚙️ Configuración

### Expresiones Regulares (application.properties)

```properties
# Formato de email (por defecto: aaaaaaa@dominio.cl)
app.validation.email.regex=^[a-zA-Z0-9]{7,}@[a-zA-Z0-9]+\\.[a-zA-Z]{2,3}$

# Formato de contraseña (configurable)
app.validation.password.regex=^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$
```

### JWT Configuration

```properties
jwt.secret=mySecretKey123456789mySecretKey123456789mySecretKey123456789
jwt.expiration=86400000
jwt.issuer=nisum-api
```

## 🏗️ Arquitectura y Patrones de Diseño

### Arquitectura por Capas

```
├── Controller Layer    (REST endpoints)
├── Service Layer      (Business logic)
├── Repository Layer   (Data access)
├── Entity Layer       (Domain models)
└── DTO Layer         (Data transfer)
```

### Patrones Implementados

1. **MVC (Model-View-Controller)**
   - Separación clara de responsabilidades
   - Controllers para endpoints REST
   - Services para lógica de negocio

2. **Repository Pattern**
   - Abstracción de acceso a datos
   - Spring Data JPA repositories

3. **Builder Pattern**
   - Construcción fluida de entidades y DTOs
   - Código más legible y mantenible

4. **Strategy Pattern**
   - Diferentes estrategias de validación
   - Manejo de errores específicos

5. **Factory Method**
   - Creación de objetos complejos
   - Factory methods en services

6. **Dependency Injection**
   - Inversión de control con Spring
   - Testabilidad mejorada

## 📊 Diagrama de la Solución

```mermaid
graph TB
    A[Cliente HTTP] --> B[UserController]
    B --> C[GlobalExceptionHandler]
    B --> D[UserService]
    D --> E[UserRepository]
    D --> F[JwtService]
    D --> G[PasswordEncoder]
    D --> H[UserMapper]
    E --> I[(H2 Database)]
    H --> J[DTOs]
    
    subgraph "Validation Layer"
        K[Email Validation]
        L[Password Validation]
        M[Phone Validation]
    end
    
    D --> K
    D --> L
    D --> M
    
    subgraph "Security Layer"
        N[Spring Security]
        O[JWT Authentication]
    end
    
    B --> N
    F --> O
    
    subgraph "Documentation Layer"
        P[Swagger/OpenAPI]
    end
    
    B --> P
```

### Flujo de Registro de Usuario

```mermaid
sequenceDiagram
    participant C as Cliente
    participant UC as UserController
    participant US as UserService
    participant UR as UserRepository
    participant JS as JwtService
    participant PE as PasswordEncoder
    
    C->>UC: POST /api/users/register
    UC->>US: registerUser(request)
    US->>US: validateUserRequest()
    US->>UR: existsByEmail(email)
    UR-->>US: false
    US->>PE: encode(password)
    PE-->>US: encodedPassword
    US->>UR: save(user)
    UR-->>US: savedUser
    US->>JS: generateToken(email, userId)
    JS-->>US: jwtToken
    US->>UR: save(userWithToken)
    UR-->>US: finalUser
    US-->>UC: UserRegistrationResponse
    UC-->>C: 201 Created + JSON Response
```

## 🗄️ Estructura de Base de Datos

### Tabla: users
| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | VARCHAR(36) | UUID único del usuario |
| name | VARCHAR(100) | Nombre completo |
| email | VARCHAR(100) | Email único |
| password | VARCHAR(255) | Contraseña encriptada |
| created | TIMESTAMP | Fecha de creación |
| modified | TIMESTAMP | Fecha de modificación |
| last_login | TIMESTAMP | Último login |
| token | TEXT | Token JWT |
| is_active | BOOLEAN | Estado activo |

### Tabla: phones
| Campo | Tipo | Descripción |
|-------|------|-------------|
| id | BIGINT | ID autoincremental |
| number | VARCHAR(20) | Número de teléfono |
| citycode | VARCHAR(10) | Código de ciudad |
| countrycode | VARCHAR(10) | Código de país |
| user_id | VARCHAR(36) | FK a users.id |

## 🔧 Herramientas de Desarrollo

### Build y Dependencias
- **Maven**: Gestión de dependencias y build
- **Spring Boot Starter**: Configuración automática
- **Spring Boot DevTools**: Hot reload en desarrollo

### Testing
- **JUnit 5**: Framework de testing
- **Mockito**: Mocking para tests unitarios
- **Spring Boot Test**: Tests de integración
- **MockMvc**: Testing de controllers

### Documentación
- **SpringDoc OpenAPI**: Generación automática de documentación
- **Swagger UI**: Interfaz web para documentación

### Calidad de Código
- **Spring Boot Actuator**: Métricas y monitoreo
- **Validation**: Bean Validation con anotaciones
- **Logging**: SLF4J con Logback

## 📝 Ejemplos de Uso

### Usando cURL

```bash
# Registrar usuario
curl -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Juan Rodriguez",
    "email": "juan1234@rodriguez.org", 
    "password": "Hunter123!",
    "phones": [{
      "number": "1234567",
      "citycode": "1", 
      "contrycode": "57"
    }]
  }'

# Health check
curl http://localhost:8080/api/users/health

# Obtener estadísticas
curl http://localhost:8080/api/users/stats
```

### Usando Postman

1. Importar la colección desde Swagger: `http://localhost:8080/api/v3/api-docs`
2. Configurar environment con `baseUrl = http://localhost:8080/api`
3. Ejecutar requests de ejemplo

## 🚨 Manejo de Errores

La API devuelve errores en formato JSON estándar:

| Status Code | Descripción | Ejemplo |
|-------------|-------------|---------|
| 400 | Bad Request | Validación fallida |
| 409 | Conflict | Email ya registrado |
| 500 | Internal Server Error | Error interno |

```json
{
    "mensaje": "El correo ya esta registrado"
}
```

## 📚 Referencias

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Security Reference](https://spring.io/projects/spring-security)
- [JWT.io](https://jwt.io/)
- [H2 Database Documentation](https://h2database.com/)
- [OpenAPI 3 Specification](https://swagger.io/specification/)

## 👥 Contribución

1. Fork el proyecto
2. Crear feature branch (`git checkout -b feature/nueva-funcionalidad`)
3. Commit cambios (`git commit -am 'Agregar nueva funcionalidad'`)
4. Push al branch (`git push origin feature/nueva-funcionalidad`)
5. Crear Pull Request

## 📄 Licencia

Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para más detalles.

---

**Desarrollado con ❤️ para Nisum**