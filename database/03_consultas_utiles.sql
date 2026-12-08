-- =====================================================================
-- 3) Consultas útiles para revisar los datos (y para capturas del informe)
--    psql -U postgres -d biblioteca -f database/03_consultas_utiles.sql
-- =====================================================================

-- Usuarios con sus roles (relación N:M)
SELECT u.id, u.username, u.nombres || ' ' || u.apellidos AS nombre, u.activo,
       string_agg(r.nombre, ', ' ORDER BY r.nombre) AS roles
FROM usuario u
JOIN usuario_rol ur ON ur.usuario_id = u.id
JOIN rol r          ON r.id = ur.rol_id
GROUP BY u.id
ORDER BY u.id;

-- Catálogo con categoría y ejemplares
SELECT l.id, l.isbn, l.titulo, l.autor, c.nombre AS categoria,
       l.ejemplares_disponibles || '/' || l.ejemplares_totales AS disponibles
FROM libro l
JOIN categoria c ON c.id = l.categoria_id
WHERE l.activo
ORDER BY l.titulo;

-- Préstamos con lector, libro y si están vencidos
SELECT p.id, u.username AS lector, l.titulo, p.fecha_prestamo, p.fecha_vencimiento,
       p.fecha_devolucion, p.estado,
       (p.estado = 'ACTIVO' AND p.fecha_vencimiento < CURRENT_DATE) AS vencido,
       p.multa
FROM prestamo p
JOIN usuario u ON u.id = p.usuario_id
JOIN libro l   ON l.id = p.libro_id
ORDER BY p.id DESC;
