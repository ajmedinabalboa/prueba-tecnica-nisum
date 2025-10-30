-- Datos de ejemplo para testing
-- Este archivo se ejecuta después de schema.sql si está habilitado

-- Insertar usuario de ejemplo para testing
-- Contraseña: TestUser123!
MERGE INTO users (id, name, email, password, created, modified, last_login, token, is_active) 
VALUES (
    '550e8400-e29b-41d4-a716-446655440000',
    'Usuario de Prueba',
    'testuser@ejemplo.com',
    '$2a$12$rXGXG.PQSV/GvGHjHKj.dOlKQjYpWbhCf8XoFbO9VKj9b8JlGYJsq',
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP,
    NULL,
    true
);

-- Insertar teléfonos de ejemplo
INSERT INTO phones (number, citycode, countrycode, user_id) 
VALUES 
    ('1234567', '1', '57', '550e8400-e29b-41d4-a716-446655440000'),
    ('7654321', '2', '57', '550e8400-e29b-41d4-a716-446655440000');

-- Comentarios
-- El usuario de ejemplo tiene:
-- - Email: testuser@ejemplo.com
-- - Contraseña: TestUser123! (encriptada con BCrypt)
-- - Dos teléfonos de ejemplo
-- - Estado activo