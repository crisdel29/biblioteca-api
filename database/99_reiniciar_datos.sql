-- Borra todos los datos y reinicia los contadores (útil antes de grabar las evidencias de Postman).
-- Después reinicia la aplicación: vuelve a crear los roles, el ADMIN y el catálogo de ejemplo.
TRUNCATE TABLE prestamo, libro, categoria, usuario_rol, usuario, rol RESTART IDENTITY CASCADE;
