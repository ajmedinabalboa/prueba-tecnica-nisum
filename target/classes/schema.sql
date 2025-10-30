-- Script de creación de esquema para H2 Database
-- Ejecutado automáticamente por Spring Boot al iniciar la aplicación

-- Crear tabla de usuarios
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    modified TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    token TEXT,
    is_active BOOLEAN NOT NULL DEFAULT true
);

-- Crear índices para optimizar consultas
CREATE INDEX IF NOT EXISTS idx_user_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_user_created ON users(created);
CREATE INDEX IF NOT EXISTS idx_user_active ON users(is_active);

-- Crear tabla de teléfonos
CREATE TABLE IF NOT EXISTS phones (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    number VARCHAR(20) NOT NULL,
    citycode VARCHAR(10) NOT NULL,
    countrycode VARCHAR(10) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Crear índices para la tabla phones
CREATE INDEX IF NOT EXISTS idx_phone_user ON phones(user_id);
CREATE INDEX IF NOT EXISTS idx_phone_number ON phones(number, citycode, countrycode);

-- Comentarios explicativos
COMMENT ON TABLE users IS 'Tabla principal de usuarios del sistema';
COMMENT ON COLUMN users.id IS 'Identificador único UUID del usuario';
COMMENT ON COLUMN users.name IS 'Nombre completo del usuario';
COMMENT ON COLUMN users.email IS 'Correo electrónico único del usuario';
COMMENT ON COLUMN users.password IS 'Contraseña encriptada con BCrypt';
COMMENT ON COLUMN users.created IS 'Fecha y hora de creación del usuario';
COMMENT ON COLUMN users.modified IS 'Fecha y hora de última modificación';
COMMENT ON COLUMN users.last_login IS 'Fecha y hora del último inicio de sesión';
COMMENT ON COLUMN users.token IS 'Token JWT del usuario';
COMMENT ON COLUMN users.is_active IS 'Indica si el usuario está activo en el sistema';

COMMENT ON TABLE phones IS 'Tabla de teléfonos asociados a usuarios';
COMMENT ON COLUMN phones.id IS 'Identificador único autoincremental del teléfono';
COMMENT ON COLUMN phones.number IS 'Número de teléfono';
COMMENT ON COLUMN phones.citycode IS 'Código de ciudad';
COMMENT ON COLUMN phones.countrycode IS 'Código de país';
COMMENT ON COLUMN phones.user_id IS 'Referencia al usuario propietario del teléfono';