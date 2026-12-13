-- =====================================================
-- BASE DE DATOS: biblioteca  (VERSIÓN 2)
-- Proyecto 2: Sistema de gestión de biblioteca universitaria
-- Java + NetBeans + MySQL (MVC)
-- Todos los integrantes deben usar ESTE script sin cambiar
-- nombres de tablas ni columnas. Si alguien necesita un
-- cambio, se avisa al grupo y se actualiza el script.
--
-- CAMBIOS DE LA V2 (solo se AGREGA, nada se renombra ni se elimina):
--   * 4 vistas para FrmConsultas / FrmDevolucion (sección VISTAS).
--     Las vistas NO son tablas: se siguen usando 6 tablas.
--   * 'vencido' se calcula con fecha_limite < CURDATE() en la vista,
--     en lugar de depender de actualizar prestamo.estado a mano.
-- =====================================================
DROP DATABASE IF EXISTS biblioteca;
CREATE DATABASE biblioteca CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE biblioteca;

-- -----------------------------------------------------
-- TABLAS
-- -----------------------------------------------------
CREATE TABLE estudiante (
  id INT AUTO_INCREMENT PRIMARY KEY,
  codigo VARCHAR(20) NOT NULL UNIQUE,
  nombre VARCHAR(100) NOT NULL,
  programa VARCHAR(100) NOT NULL,
  correo VARCHAR(100) NOT NULL UNIQUE,
  estado ENUM('activo','sancionado','inactivo') NOT NULL DEFAULT 'activo'
);

CREATE TABLE autor (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100) NOT NULL,
  nacionalidad VARCHAR(50)
);

CREATE TABLE categoria (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(60) NOT NULL UNIQUE
);

CREATE TABLE libro (
  id INT AUTO_INCREMENT PRIMARY KEY,
  isbn VARCHAR(20) NOT NULL UNIQUE,
  titulo VARCHAR(150) NOT NULL,
  id_autor INT NOT NULL,
  id_categoria INT NOT NULL,
  ejemplares_total INT NOT NULL,
  ejemplares_disponibles INT NOT NULL,
  CONSTRAINT fk_libro_autor FOREIGN KEY (id_autor) REFERENCES autor(id),
  CONSTRAINT fk_libro_categoria FOREIGN KEY (id_categoria) REFERENCES categoria(id),
  CONSTRAINT chk_ejemplares CHECK (ejemplares_total >= 0
                               AND ejemplares_disponibles >= 0
                               AND ejemplares_disponibles <= ejemplares_total)
);

CREATE TABLE prestamo (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_estudiante INT NOT NULL,
  fecha_prestamo DATE NOT NULL,
  fecha_limite DATE NOT NULL,
  estado ENUM('activo','finalizado','vencido') NOT NULL DEFAULT 'activo',
  CONSTRAINT fk_prestamo_estudiante FOREIGN KEY (id_estudiante) REFERENCES estudiante(id),
  CONSTRAINT chk_fechas CHECK (fecha_limite >= fecha_prestamo)
);

CREATE TABLE detalle_prestamo (
  id INT AUTO_INCREMENT PRIMARY KEY,
  id_prestamo INT NOT NULL,
  id_libro INT NOT NULL,
  fecha_devolucion DATE NULL,  -- NULL = aún no devuelto
  CONSTRAINT fk_detalle_prestamo FOREIGN KEY (id_prestamo) REFERENCES prestamo(id),
  CONSTRAINT fk_detalle_libro FOREIGN KEY (id_libro) REFERENCES libro(id)
);

-- -----------------------------------------------------
-- DATOS INICIALES
-- (lo demás se ingresa desde el sistema)
-- -----------------------------------------------------
INSERT INTO categoria (nombre) VALUES
('Novela'),
('Cuento'),
('Programación'),
('Bases de datos'),
('Ingeniería de software'),
('Sistemas y redes');

INSERT INTO autor (nombre, nacionalidad) VALUES
('Gabriel García Márquez', 'Colombia'),
('Isabel Allende', 'Chile'),
('Jorge Luis Borges', 'Argentina'),
('Mario Vargas Llosa', 'Perú'),
('Andrew S. Tanenbaum', 'Estados Unidos'),
('Robert C. Martin', 'Estados Unidos'),
('Abraham Silberschatz', 'Estados Unidos'),
('Ian Sommerville', 'Reino Unido'),
('Ramez Elmasri', 'Estados Unidos');

-- Los ISBN son de ejemplo (de prueba)
INSERT INTO libro (isbn, titulo, id_autor, id_categoria, ejemplares_total, ejemplares_disponibles) VALUES
('978-0-000-00001-1', 'Cien años de soledad', 1, 1, 4, 4),
('978-0-000-00002-2', 'El amor en los tiempos del cólera', 1, 1, 3, 3),
('978-0-000-00003-3', 'La casa de los espíritus', 2, 1, 3, 3),
('978-0-000-00004-4', 'Ficciones', 3, 2, 2, 2),
('978-0-000-00005-5', 'La ciudad y los perros', 4, 1, 2, 2),
('978-0-000-00006-6', 'Sistemas operativos modernos', 5, 6, 3, 3),
('978-0-000-00007-7', 'Redes de computadoras', 5, 6, 2, 2),
('978-0-000-00008-8', 'Clean Code', 6, 3, 3, 3),
('978-0-000-00009-9', 'Fundamentos de bases de datos', 7, 4, 4, 4),
('978-0-000-00010-0', 'Sistemas de bases de datos', 9, 4, 2, 2),
('978-0-000-00011-1', 'Ingeniería de software', 8, 5, 5, 5),
('978-0-000-00012-2', 'Arquitectura limpia', 6, 5, 2, 2);

-- Estudiantes de prueba (nombres ficticios)
INSERT INTO estudiante (codigo, nombre, programa, correo, estado) VALUES
('1152001', 'Laura Gómez', 'Ingeniería de Sistemas', 'laura.gomez@ejemplo.edu.co', 'activo'),
('1152002', 'Carlos Ramírez', 'Ingeniería de Sistemas', 'carlos.ramirez@ejemplo.edu.co','activo'),
('1152003', 'Valentina Rojas', 'Derecho', 'valentina.rojas@ejemplo.edu.co','activo'),
('1152004', 'Andrés Pérez', 'Ingeniería Civil', 'andres.perez@ejemplo.edu.co', 'activo'),
('1152005', 'Camila Torres', 'Enfermería', 'camila.torres@ejemplo.edu.co', 'activo'),
('1152006', 'Julián Castro', 'Administración', 'julian.castro@ejemplo.edu.co', 'sancionado');

-- -----------------------------------------------------
-- VISTAS (NUEVO EN V2) - no cuentan como tablas
-- El DAO las consulta con SELECT normal, sin JOINs repetidos.
-- -----------------------------------------------------

-- Libros que siguen prestados y quién los tiene (FrmDevolucion / FrmConsultas).
-- 'vencido' = 1 si la fecha límite ya pasó.
CREATE VIEW v_libros_prestados AS
SELECT d.id AS id_detalle,
       p.id AS id_prestamo,
       e.id AS id_estudiante,
       e.codigo,
       e.nombre AS estudiante,
       l.id AS id_libro,
       l.titulo,
       p.fecha_prestamo,
       p.fecha_limite,
       (p.fecha_limite < CURDATE()) AS vencido
FROM detalle_prestamo d
JOIN prestamo p   ON d.id_prestamo = p.id
JOIN estudiante e ON p.id_estudiante = e.id
JOIN libro l      ON d.id_libro = l.id
WHERE d.fecha_devolucion IS NULL;

-- Solo los vencidos (FrmConsultas: "préstamos vencidos").
CREATE VIEW v_prestamos_vencidos AS
SELECT * FROM v_libros_prestados WHERE vencido = 1;

-- Historial completo por estudiante (FrmConsultas: "historial").
-- Uso: SELECT * FROM v_historial_estudiante WHERE codigo = ?
CREATE VIEW v_historial_estudiante AS
SELECT e.codigo,
       e.nombre AS estudiante,
       l.titulo,
       p.fecha_prestamo,
       p.fecha_limite,
       d.fecha_devolucion
FROM detalle_prestamo d
JOIN prestamo p   ON d.id_prestamo = p.id
JOIN estudiante e ON p.id_estudiante = e.id
JOIN libro l      ON d.id_libro = l.id;

-- Libros más prestados (FrmConsultas: "libros más prestados").
CREATE VIEW v_libros_mas_prestados AS
SELECT l.id, l.titulo, COUNT(*) AS veces_prestado
FROM detalle_prestamo d
JOIN libro l ON d.id_libro = l.id
GROUP BY l.id, l.titulo
ORDER BY veces_prestado DESC;

-- -----------------------------------------------------
-- OPCIONAL: un préstamo de ejemplo para probar las consultas.
-- Descomenten estas líneas si lo quieren.
-- (El UPDATE descuenta el ejemplar, como lo haría el sistema.)
-- -----------------------------------------------------
-- INSERT INTO prestamo (id_estudiante, fecha_prestamo, fecha_limite, estado)
-- VALUES (1, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'activo');
-- INSERT INTO detalle_prestamo (id_prestamo, id_libro) VALUES (1, 1);
-- UPDATE libro SET ejemplares_disponibles = ejemplares_disponibles - 1 WHERE id = 1;
--
-- SELECT * FROM v_libros_prestados;
