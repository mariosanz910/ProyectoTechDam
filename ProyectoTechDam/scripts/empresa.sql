-- techdam_completo.sql
-- Script para crear la BD TechDAM completa con tablas, índices, datos, procedimientos y función

DROP DATABASE IF EXISTS techdam_completo;
CREATE DATABASE techdam_completo;
USE techdam_completo;

-- Tabla empleados (incluye departamento y activo para el ejemplo)
CREATE TABLE empleados (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           nombre VARCHAR(100) NOT NULL,
                           salario DECIMAL(12,2) NOT NULL,
                           departamento VARCHAR(50),
                           activo BOOLEAN DEFAULT TRUE
);

CREATE INDEX idx_empleados_departamento ON empleados(departamento);

-- Tabla proyectos
CREATE TABLE proyectos (
                           id INT AUTO_INCREMENT PRIMARY KEY,
                           nombre VARCHAR(100) NOT NULL,
                           presupuesto DECIMAL(14,2) NOT NULL
);

CREATE INDEX idx_proyectos_nombre ON proyectos(nombre);

-- Tabla asignaciones
CREATE TABLE asignaciones (
                              id INT AUTO_INCREMENT PRIMARY KEY,
                              empleado_id INT NOT NULL,
                              proyecto_id INT NOT NULL,
                              fecha_asignacion DATE NOT NULL,
                              FOREIGN KEY (empleado_id) REFERENCES empleados(id) ON DELETE CASCADE ON UPDATE CASCADE,
                              FOREIGN KEY (proyecto_id) REFERENCES proyectos(id) ON DELETE CASCADE ON UPDATE CASCADE
);

CREATE INDEX idx_asignaciones_empleado ON asignaciones(empleado_id);
CREATE INDEX idx_asignaciones_proyecto ON asignaciones(proyecto_id);

-- Datos de prueba (al menos 5 registros en cada tabla)
INSERT INTO empleados (nombre, salario, departamento, activo) VALUES
                                                                  ('Ana García', 2200.00, 'Desarrollo', TRUE),
                                                                  ('Luis Pérez', 1800.00, 'Desarrollo', TRUE),
                                                                  ('Marta Ruiz', 2400.00, 'QA', TRUE),
                                                                  ('Pedro López', 2000.00, 'Operaciones', TRUE),
                                                                  ('Lucía Martínez', 2100.00, 'Desarrollo', TRUE);

INSERT INTO proyectos (nombre, presupuesto) VALUES
                                                ('Proyecto A', 15000.00),
                                                ('Proyecto B', 8000.00),
                                                ('Proyecto C', 12000.00),
                                                ('Proyecto D', 5000.00),
                                                ('Proyecto E', 20000.00);

-- Asignaciones de prueba (5+)
INSERT INTO asignaciones (empleado_id, proyecto_id, fecha_asignacion) VALUES
                                                                          (1, 1, CURDATE()),
                                                                          (2, 1, CURDATE()),
                                                                          (3, 2, CURDATE()),
                                                                          (4, 3, CURDATE()),
                                                                          (5, 4, CURDATE());

-- Procedimiento 1: asignar empleado a proyecto (simple)
DELIMITER $$
CREATE PROCEDURE asignar_empleado_a_proyecto(IN emp_id INT, IN proy_id INT)
BEGIN
INSERT INTO asignaciones (empleado_id, proyecto_id, fecha_asignacion)
VALUES (emp_id, proy_id, CURDATE());
END$$
DELIMITER ;

-- Procedimiento 2: actualizar salarios por departamento (ejemplo con OUT)
DELIMITER $$
CREATE PROCEDURE actualizar_salario_departamento(
    IN p_departamento VARCHAR(50),
    IN p_porcentaje DECIMAL(5,2),
    OUT p_empleados_actualizados INT
)
BEGIN
UPDATE empleados
SET salario = salario * (1 + p_porcentaje / 100)
WHERE departamento = p_departamento AND activo = TRUE;
SET p_empleados_actualizados = ROW_COUNT();
END$$
DELIMITER ;

-- Función: contar asignaciones de un proyecto
DELIMITER $$
CREATE FUNCTION contar_asignaciones_proyecto(p_proy_id INT) RETURNS INT
    DETERMINISTIC
BEGIN
    DECLARE cnt INT;
SELECT COUNT(*) INTO cnt FROM asignaciones WHERE proyecto_id = p_proy_id;
RETURN cnt;
END$$
DELIMITER ;

-- Consultas de comprobación (opcionales)
SELECT COUNT(*) AS empleados_total FROM empleados;
SELECT COUNT(*) AS proyectos_total FROM proyectos;
SELECT COUNT(*) AS asignaciones_total FROM asignaciones;
