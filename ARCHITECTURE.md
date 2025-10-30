# Diagramas de Arquitectura - API RESTful Nisum

## Diagrama de Componentes

```mermaid
graph TB
    subgraph "Cliente"
        A[Navegador Web]
        B[Aplicación Móvil]
        C[Sistema Externo]
    end
    
    subgraph "Presentation Layer"
        D[UserController]
        E[GlobalExceptionHandler]
        F[Swagger UI]
    end
    
    subgraph "Business Layer"
        G[UserService]
        H[JwtService]
        I[UserMapper]
    end
    
    subgraph "Data Access Layer"
        J[UserRepository]
        K[PhoneRepository]
    end
    
    subgraph "Security Layer"
        L[Spring Security]
        M[PasswordEncoder]
        N[JWT Filter]
    end
    
    subgraph "Database"
        O[(H2 Database)]
        P[users table]
        Q[phones table]
    end
    
    A --> D
    B --> D
    C --> D
    D --> E
    D --> G
    G --> H
    G --> I
    G --> J
    J --> K
    D --> L
    G --> M
    L --> N
    J --> O
    K --> O
    O --> P
    O --> Q
```

## Diagrama de Secuencia - Registro de Usuario

```mermaid
sequenceDiagram
    participant Cliente
    participant UserController
    participant GlobalExceptionHandler
    participant UserService
    participant UserMapper
    participant UserRepository
    participant PasswordEncoder
    participant JwtService
    participant H2Database
    
    Cliente->>UserController: POST /api/users/register
    UserController->>UserService: registerUser(request)
    
    alt Validación exitosa
        UserService->>UserService: validateUserRequest()
        UserService->>UserRepository: existsByEmail(email)
        UserRepository->>H2Database: SELECT FROM users WHERE email = ?
        H2Database-->>UserRepository: No existe
        UserRepository-->>UserService: false
        
        UserService->>UserMapper: toEntity(request)
        UserMapper-->>UserService: User entity
        
        UserService->>PasswordEncoder: encode(password)
        PasswordEncoder-->>UserService: encodedPassword
        
        UserService->>UserRepository: save(user)
        UserRepository->>H2Database: INSERT INTO users
        H2Database-->>UserRepository: Usuario guardado
        UserRepository-->>UserService: savedUser
        
        UserService->>JwtService: generateToken(email, userId)
        JwtService-->>UserService: JWT token
        
        UserService->>UserRepository: save(userWithToken)
        UserRepository->>H2Database: UPDATE users SET token
        H2Database-->>UserRepository: Token actualizado
        UserRepository-->>UserService: finalUser
        
        UserService->>UserMapper: toResponse(user)
        UserMapper-->>UserService: UserRegistrationResponse
        UserService-->>UserController: response
        UserController-->>Cliente: 201 Created + JSON
        
    else Email ya existe
        UserService->>UserRepository: existsByEmail(email)
        UserRepository-->>UserService: true
        UserService-->>GlobalExceptionHandler: EmailAlreadyExistsException
        GlobalExceptionHandler-->>Cliente: 409 Conflict + Error JSON
        
    else Validación fallida
        UserService-->>GlobalExceptionHandler: IllegalArgumentException
        GlobalExceptionHandler-->>Cliente: 400 Bad Request + Error JSON
    end
```

## Diagrama de Flujo - Validaciones

```mermaid
flowchart TD
    A[Inicio Validación] --> B{Request nula?}
    B -->|Sí| C[Lanzar IllegalArgumentException]
    B -->|No| D{Email válido?}
    
    D -->|No| E[Error: Formato email inválido]
    D -->|Sí| F{Contraseña válida?}
    
    F -->|No| G[Error: Formato contraseña inválido]
    F -->|Sí| H{Teléfonos presentes?}
    
    H -->|No| I[Error: Teléfonos requeridos]
    H -->|Sí| J[Validar cada teléfono]
    
    J --> K{Teléfono válido?}
    K -->|No| L[Error: Formato teléfono inválido]
    K -->|Sí| M{Más teléfonos?}
    
    M -->|Sí| J
    M -->|No| N[Validación exitosa]
    
    C --> O[Fin]
    E --> O
    G --> O
    I --> O
    L --> O
    N --> O
```

## Diagrama de Clases Simplificado

```mermaid
classDiagram
    class User {
        -String id
        -String name
        -String email
        -String password
        -LocalDateTime created
        -LocalDateTime modified
        -LocalDateTime lastLogin
        -String token
        -Boolean isActive
        -List~Phone~ phones
        +builder() UserBuilder
        +updateLastLogin()
        +activate()
        +deactivate()
    }
    
    class Phone {
        -Long id
        -String number
        -String citycode
        -String countrycode
        -User user
        +builder() PhoneBuilder
        +getFullNumber() String
    }
    
    class UserRegistrationRequest {
        -String name
        -String email
        -String password
        -List~PhoneRequest~ phones
        +builder() Builder
    }
    
    class UserRegistrationResponse {
        -String id
        -String name
        -String email
        -LocalDateTime created
        -LocalDateTime modified
        -LocalDateTime lastLogin
        -String token
        -Boolean isActive
        -List~PhoneResponse~ phones
        +builder() Builder
    }
    
    class UserService {
        -UserRepository userRepository
        -UserMapper userMapper
        -JwtService jwtService
        -PasswordEncoder passwordEncoder
        +registerUser(request) UserRegistrationResponse
        +findUserByEmail(email) UserRegistrationResponse
        +validateUserRequest(request)
    }
    
    class UserController {
        -UserService userService
        +registerUser(request) ResponseEntity
        +getUserByEmail(email) ResponseEntity
        +getUserById(id) ResponseEntity
    }
    
    User ||--o{ Phone : "tiene"
    UserService --> User
    UserService --> UserRegistrationRequest
    UserService --> UserRegistrationResponse
    UserController --> UserService
    UserController --> UserRegistrationRequest
    UserController --> UserRegistrationResponse
```

## Diagrama de Arquitectura Hexagonal

```mermaid
graph TB
    subgraph "Infrastructure Layer"
        A[REST Controllers]
        B[Spring Security]
        C[H2 Database]
        D[JPA Repositories]
    end
    
    subgraph "Application Layer"
        E[User Service]
        F[JWT Service]
        G[Validation Service]
    end
    
    subgraph "Domain Layer"
        H[User Entity]
        I[Phone Entity]
        J[Business Rules]
    end
    
    subgraph "Ports"
        K[UserRepository Port]
        L[Authentication Port]
        M[Validation Port]
    end
    
    A --> E
    B --> F
    C --> D
    D --> K
    E --> H
    E --> I
    E --> J
    F --> L
    G --> M
    K --> E
    L --> E
    M --> E
```

## Diagrama de Despliegue

```mermaid
graph TB
    subgraph "Development Environment"
        A[Local Machine]
        B[Maven Build]
        C[Spring Boot App]
        D[H2 In-Memory DB]
        E[Embedded Tomcat]
    end
    
    subgraph "Testing Environment"
        F[CI/CD Pipeline]
        G[Automated Tests]
        H[Test Reports]
    end
    
    subgraph "Production Environment"
        I[Application Server]
        J[Load Balancer]
        K[Database Server]
        L[Monitoring]
    end
    
    A --> B
    B --> C
    C --> D
    C --> E
    
    F --> G
    G --> H
    
    J --> I
    I --> K
    I --> L
```

## Patrones de Diseño Implementados

```mermaid
mindmap
  root((Patrones de Diseño))
    Creacionales
      Builder Pattern
        User.builder()
        Phone.builder()
        DTOs builders
      Factory Method
        ErrorResponse factories
        JWT token creation
    Estructurales
      Repository Pattern
        UserRepository
        PhoneRepository
      Mapper Pattern
        UserMapper
        DTO conversions
    Comportamentales
      Strategy Pattern
        Validation strategies
        Error handling strategies
      Template Method
        User registration flow
        Token generation flow
      Observer Pattern
        Spring Events
        Audit logging
```