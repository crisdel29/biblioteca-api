-- =====================================================================
-- 1) Crear la base de datos (ejecutar conectado a la base "postgres")
--    psql -U postgres -f database/01_crear_base_datos.sql
--    o en pgAdmin: clic derecho en Databases > Create > Database "biblioteca"
-- =====================================================================
CREATE DATABASE biblioteca
    WITH ENCODING 'UTF8'
    TEMPLATE template0;
