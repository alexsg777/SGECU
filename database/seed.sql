-- ============================================================================
-- SGECU - Datos iniciales (seed)
-- ============================================================================
-- Ejecutar DESPUÉS de schema.sql, seleccionando la base de datos:
--   mysql -u <usuario> -p --database=sgecu < database/seed.sql
--
-- Contenido: únicamente catálogos públicos necesarios para que los DAO y
-- controladores puedan iniciar (estados, tipos, motivos, días festivos y
-- programas educativos). Los IDs son explícitos porque el código Java usa
-- valores fijos (por ejemplo: estado 1 = PROGRAMADO, 3 = CANCELADO;
-- tipo de reporte 1/2/3).
--
-- NO incluye: usuarios, contraseñas, respuestas de seguridad, correos,
-- eventos, grupos, notificaciones ni reportes. El administrador inicial
-- debe crearse manualmente de forma segura; consulte database/README.md.
--
-- Este script NO contiene DROP ni TRUNCATE: está diseñado para ejecutarse
-- una sola vez sobre una base de datos recién creada por schema.sql.
-- ============================================================================

SET NAMES utf8mb4;

-- 1. Estados de evento (usado por EventoController y por la vista)
INSERT INTO `estado_evento` (`Id_Estado_Evento`, `Nombre_Estado`) VALUES
  (1, 'PROGRAMADO'),
  (2, 'REALIZADO'),
  (3, 'CANCELADO');

-- 2. Tipos de evento (ReporteDAO filtra 'INTERNO' / 'EXTERNO')
INSERT INTO `tipo_evento` (`Id_Tipo_Evento`, `Nombre_Tipo`) VALUES
  (1, 'INTERNO'),
  (2, 'EXTERNO');

-- 3. Tipos de convocatoria
INSERT INTO `tipo_convocatoria` (`Id_Tipo_Convocatoria`, `Nombre_Convocatoria`) VALUES
  (1, 'GENERAL'),
  (2, 'POR_GRUPOS');

-- 4. Tipos de reporte (ReporteController usa los IDs 1, 2 y 3)
INSERT INTO `tipo_reporte` (`Id_Tipo_Reporte`, `Nombre_Tipo`) VALUES
  (1, 'Todos los Eventos'),
  (2, 'Eventos Internos'),
  (3, 'Eventos Externos');

-- 5. Motivos de cancelación automática por fin de semana
--    EventoController genera 'Inhábil: Sábado' e 'Inhábil: Domingo' y
--    EventoDAO.obtenerOCrearMotivoCancelacion los reutiliza o crea.
INSERT INTO `motivo_cancelacion` (`Id_Motivo`, `Tipo_Motivo`, `Descripcion`) VALUES
  (1, 'Inhábil', 'Inhábil: Sábado'),
  (2, 'Inhábil', 'Inhábil: Domingo');

-- 6. Programas educativos (catálogo público; sin datos de alumnos ni personal)
INSERT INTO `programa_educativo` (`Id_Programa`, `Nombre_Programa`, `Siglas`) VALUES
  (1, 'Ingeniería en Tecnologías de la Información e Innovación Digital', 'TIID'),
  (2, 'Licenciatura en Contaduría', 'LC'),
  (3, 'Licenciatura en Mercadotecnia y Negocios', 'LMN'),
  (4, 'Licenciatura en Administracion', 'LA');

-- 7. Días festivos (catálogo público de uso general)
--    es_recurrente = 1: se calcula para cualquier año con mes/día.
--    es_recurrente = 0: fecha concreta (movibles) para 2026-2028.
--    Para años posteriores, agregue nuevas filas con es_recurrente = 0.
INSERT INTO `dia_festivo` (`id_dia_festivo`, `descripcion`, `es_recurrente`, `mes`, `dia`, `fecha`) VALUES
  (1,  'Año Nuevo',                                     1,  1,  1, NULL),
  (2,  'Día del Trabajo',                               1,  5,  1, NULL),
  (3,  'Aniversario de la Batalla de Puebla',           1,  5,  5, NULL),
  (4,  'Día del Maestro',                               1,  5, 15, NULL),
  (5,  'Aniversario de la Independencia de México',     1,  9, 16, NULL),
  (6,  'Día de la Raza',                                1, 10, 12, NULL),
  (7,  'Día de Muertos',                                1, 11,  2, NULL),
  (8,  'Navidad',                                       1, 12, 25, NULL),
  (9,  'Aniversario de la Constitución Mexicana',       0, NULL, NULL, '2026-02-02'),
  (10, 'Natalicio de Benito Juárez',                    0, NULL, NULL, '2026-03-16'),
  (11, 'Jueves Santo',                                  0, NULL, NULL, '2026-04-02'),
  (12, 'Viernes Santo',                                 0, NULL, NULL, '2026-04-03'),
  (13, 'Aniversario de la Revolución Mexicana',         0, NULL, NULL, '2026-11-16'),
  (14, 'Aniversario de la Constitución Mexicana',       0, NULL, NULL, '2027-02-01'),
  (15, 'Natalicio de Benito Juárez',                    0, NULL, NULL, '2027-03-15'),
  (16, 'Jueves Santo',                                  0, NULL, NULL, '2027-03-25'),
  (17, 'Viernes Santo',                                 0, NULL, NULL, '2027-03-26'),
  (18, 'Aniversario de la Revolución Mexicana',         0, NULL, NULL, '2027-11-15'),
  (19, 'Aniversario de la Constitución Mexicana',       0, NULL, NULL, '2028-02-07'),
  (20, 'Natalicio de Benito Juárez',                    0, NULL, NULL, '2028-03-20'),
  (21, 'Jueves Santo',                                  0, NULL, NULL, '2028-04-13'),
  (22, 'Viernes Santo',                                 0, NULL, NULL, '2028-04-14'),
  (23, 'Aniversario de la Revolución Mexicana',         0, NULL, NULL, '2028-11-20');
