-- ============================================================================
-- SGECU - Datos de demostración 100% ficticios para `sgecu_demo`
-- ============================================================================
-- EJECUTAR SOLO sobre `sgecu_demo` (comando exacto en database/demo/README.md):
--   mysql -u <usuario> -p --database=sgecu_demo -e "SOURCE <ruta>/seed_demo.sql"
--
-- Requisitos previos:
--   1. database/demo/create_demo.sql
--   2. Copia temporal de database/schema.sql adaptada a `sgecu_demo`
--   3. database/seed.sql (catálogos base con IDs fijos esperados por Java)
--
-- NO contiene DROP, DELETE ni TRUNCATE. Para reejecutar de forma segura,
-- elimine únicamente `sgecu_demo` y repita la secuencia completa
-- (ver database/demo/README.md, sección «Reejecución segura»).
--
-- ADVERTENCIA DE SEGURIDAD:
--   * Todos los nombres, correos (@example.com), preguntas, respuestas y
--     contraseñas son ficticios y exclusivos de esta demostración.
--   * UsuarioDAO compara contraseñas en texto plano; las contraseñas de abajo
--     son temporales de demostración y NO deben usarse en instalaciones reales.
--   * Ningún dato procede del respaldo original SGECU_20260901_1857.sql.
-- ============================================================================

SET NAMES utf8mb4;

-- ----------------------------------------------------------------------------
-- 1. Programas educativos adicionales (los IDs 1-4 vienen de seed.sql)
-- ----------------------------------------------------------------------------
INSERT INTO `programa_educativo` (`Id_Programa`, `Nombre_Programa`, `Siglas`) VALUES
  (5, 'Ingeniería en Sistemas Computacionales', 'ISC'),
  (6, 'Administración', 'ADM');

-- ----------------------------------------------------------------------------
-- 2. Lugares ficticios de la Universidad Tecnológica del Centro
--    (Nombre_Lugar es UNIQUE; CatalogoDAO reutiliza coincidencias exactas)
-- ----------------------------------------------------------------------------
INSERT INTO `lugar` (`Id_Lugar`, `Nombre_Lugar`) VALUES
  (1, 'Universidad Tecnológica del Centro - Auditorio Principal'),
  (2, 'Universidad Tecnológica del Centro - Aula Magna'),
  (3, 'Universidad Tecnológica del Centro - Laboratorio de Innovación'),
  (4, 'Universidad Tecnológica del Centro - Cancha Deportiva'),
  (5, 'Centro de Convenciones de Ciudad Demostración'),
  (6, 'Universidad Tecnológica del Centro - Biblioteca Digital'),
  (7, 'Universidad Tecnológica del Centro - Plaza Cívica');

-- ----------------------------------------------------------------------------
-- 3. Motivos de cancelación adicionales (IDs 1-2 vienen de seed.sql)
--    Descripcion es UNIQUE; se usan los formatos de EventoController.
-- ----------------------------------------------------------------------------
INSERT INTO `motivo_cancelacion` (`Id_Motivo`, `Tipo_Motivo`, `Descripcion`) VALUES
  (3, 'Otro', 'Suspensión por condiciones climáticas'),
  (4, 'Día Festivo', 'Día Festivo: Navidad');

-- ----------------------------------------------------------------------------
-- 4. Usuarios de demostración (2 roles, 1 cuenta inactiva)
--    Correos en example.com; contraseñas temporales en texto plano.
-- ----------------------------------------------------------------------------
INSERT INTO `usuario`
  (`Id_Usuario`, `Nombre_Usuario`, `Contrasena`, `Nombre`, `Apellido_Paterno`,
   `Apellido_Materno`, `Correo`, `Pregunta_Seguridad`, `Respuesta_Seguridad`,
   `Rol`, `Estado`) VALUES
  (1, 'admin.demo',    'DemoAdmin2027!',    'Valeria', 'Ríos',     'Mendoza',
      'valeria.rios@example.com',    '¿Cuál es tu color ficticio favorito?', 'Azul de demostración', 'ADMINISTRADOR', 1),
  (2, 'coord.demo',    'DemoCoord2027!',    'Mateo',   'Salas',    'Vega',
      'mateo.salas@example.com',     '¿Cuál es tu ciudad ficticia favorita?', 'Ciudad Demostración', 'USUARIO', 1),
  (3, 'docente.demo',  'DemoDocente2027!',  'Lucía',   'Paredes',  'Núñez',
      'lucia.paredes@example.com',   '¿Cuál es tu materia ficticia favorita?', 'Lógica de demostración', 'USUARIO', 1),
  (4, 'eventos.demo',  'DemoEventos2027!',  'Diego',   'Cordero',  'Vázquez',
      'diego.cordero@example.com',   '¿Cuál es tu libro ficticio favorito?', 'Manual de Demostración', 'USUARIO', 1),
  (5, 'inactivo.demo', 'DemoInactivo2027!', 'Sofía',   'Carrasco', 'Lira',
      'sofia.carrasco@example.com',  '¿Cuál es tu estación ficticia favorita?', 'Otoño de demostración', 'USUARIO', 0);

-- ----------------------------------------------------------------------------
-- 5. Grupos por programa educativo (UNIQUE: Nombre_Grupo, Generacion, Id_Programa)
-- ----------------------------------------------------------------------------
INSERT INTO `grupo` (`Id_Grupo`, `Nombre_Grupo`, `Generacion`, `Id_Programa`) VALUES
  (1,  'TIID-2026-A', 2026, 1),
  (2,  'TIID-2026-B', 2026, 1),
  (3,  'TIID-2027-A', 2027, 1),
  (4,  'LC-2026-A',   2026, 2),
  (5,  'LMN-2026-A',  2026, 3),
  (6,  'LA-2026-A',   2026, 4),
  (7,  'ISC-2026-A',  2026, 5),
  (8,  'ISC-2027-A',  2027, 5),
  (9,  'ADM-2027-A',  2027, 6),
  (10, 'ADM-2026-B',  2026, 6);

-- ----------------------------------------------------------------------------
-- 6. Eventos (19 registros: 6 REALIZADO, 4 CANCELADO, 9 PROGRAMADO)
--    * Fechas fijas verificadas contra dia_festivo y fines de semana:
--        - CANCELADO por sábado (2026-11-21), domingo (2026-12-06),
--          Día Festivo: Navidad (2026-12-25) y clima (2027-01-15).
--        - El resto de eventos PROGRAMADO/REALIZADO caen en días hábiles.
--    * Los eventos 11 y 12 usan expresiones relativas a CURDATE() que caen
--      en día hábil (lunes a viernes) para que el panel principal y los
--      recordatorios tengan datos cercanos al momento de cargar la demo.
--      Dichas expresiones se evalúan al ejecutar este script.
--    * Estado: 1=PROGRAMADO, 2=REALIZADO, 3=CANCELADO
--      Tipo:    1=INTERNO, 2=EXTERNO
--      Convoc:  1=GENERAL, 2=POR_GRUPOS
-- ----------------------------------------------------------------------------
INSERT INTO `evento`
  (`Id_Evento`, `Nombre_Evento`, `Id_Tipo_Evento`, `Fecha`, `Hora`, `Id_Lugar`,
   `Descripcion`, `Id_Estado_Evento`, `Id_Tipo_Convocatoria`,
   `Id_Motivo_Cancelacion`, `Id_Usuario`) VALUES
  (1,  'Inauguración del Semestre Académico 2026-B', 1, '2026-09-14', '09:00:00', 1,
       'Ceremonia de apertura del semestre para la comunidad de la Universidad Tecnológica del Centro.',
       2, 1, NULL, 1),
  (2,  'Feria de Innovación Tecnológica 2026', 2, '2026-10-06', '10:00:00', 3,
       'Exposición de prototipos y soluciones tecnológicas desarrolladas por estudiantes invitados.',
       2, 1, NULL, 2),
  (3,  'Semana de la Ciencia y la Tecnología', 1, '2026-10-22', '11:00:00', 2,
       'Charlas y demostraciones académicas con participación de grupos de los programas tecnológicos.',
       2, 2, NULL, 3),
  (4,  'Foro Regional de Emprendimiento Universitario', 2, '2026-11-12', '09:30:00', 5,
       'Encuentro regional de ideas de negocio y planes de incubación universitaria.',
       2, 1, NULL, 1),
  (5,  'Jornada de Integración Universitaria', 1, '2026-11-26', '13:00:00', 4,
       'Actividades deportivas y culturales de integración entre programas educativos.',
       2, 2, NULL, 2),
  (6,  'Presentación de Proyectos Finales TIID', 1, '2026-12-10', '10:00:00', 3,
       'Defensa pública de proyectos integradores de los grupos de Ingeniería en Tecnologías de la Información.',
       2, 2, NULL, 3),
  (7,  'Torneo Deportivo Interprogramas 2026', 1, '2026-11-21', '08:00:00', 4,
       'Evento cancelado por: Inhábil: Sábado | Competencia deportiva entre programas educativos.',
       3, 1, 1, 2),
  (8,  'Feria de Libros de la Comunidad', 1, '2026-12-06', '10:00:00', 6,
       'Evento cancelado por: Inhábil: Domingo | Intercambio de material bibliográfico.',
       3, 1, 2, 3),
  (9,  'Concierto de Fin de Año 2026', 1, '2026-12-25', '18:00:00', 1,
       'Evento cancelado por: Día Festivo: Navidad | Presentación musical de la comunidad universitaria.',
       3, 1, 4, 1),
  (10, 'Visita Guiada al Centro de Investigación', 2, '2027-01-15', '09:00:00', 5,
       'Evento cancelado por: Suspensión por condiciones climáticas | Recorrido por laboratorios invitados.',
       3, 2, 3, 4),
  (11, 'Jornada de Integración Universitaria - Bienvenida',
       1,
       DATE_ADD(CURDATE(), INTERVAL CASE DAYOFWEEK(CURDATE()) WHEN 1 THEN 1 WHEN 7 THEN 2 ELSE 0 END DAY),
       '09:00:00', 1,
       'Sesión de bienvenida para estudiantes de nuevo ingreso de la Universidad Tecnológica del Centro.',
       1, 1, NULL, 1),
  (12, 'Taller de Orientación Académica para Nuevos Estudiantes',
       1,
       DATE_ADD(CURDATE(), INTERVAL CASE DAYOFWEEK(CURDATE()) WHEN 6 THEN 3 WHEN 7 THEN 2 WHEN 1 THEN 1 ELSE 1 END DAY),
       '11:00:00', 2,
       'Taller de inducción al plan de estudios y servicios académicos para grupos de primer semestre.',
       1, 2, NULL, 3),
  (13, 'Semana Académica 2027', 1, '2027-02-18', '09:00:00', 1,
       'Conferencias magistrales, mesas redondas y exposición de trabajos académicos.',
       1, 1, NULL, 1),
  (14, 'Feria de Innovación Tecnológica 2027', 2, '2027-03-11', '10:00:00', 3,
       'Convocatoria abierta de prototipos con instituciones y empresas invitadas de la región demostrativa.',
       1, 1, NULL, 2),
  (15, 'Simposio de Investigación Aplicada', 2, '2027-04-15', '09:30:00', 5,
       'Presentación de ponencias de investigación aplicada y colaboración interinstitucional.',
       1, 1, NULL, 1),
  (16, 'Día de la Carrera: Ingeniería en Sistemas Computacionales',
       1, '2027-05-06', '12:00:00', 2,
       'Actividades de vinculación y panel de egresados para los grupos de la carrera.',
       1, 2, NULL, 3),
  (17, 'Feria de Empleo Universitaria 2027', 2, '2027-05-20', '10:00:00', 5,
       'Espacio de reclutamiento y orientación profesional con organizaciones invitadas.',
       1, 1, NULL, 4),
  (18, 'Ceremonia de Graduación 2027', 1, '2027-06-03', '11:00:00', 1,
       'Entrega de títulos y reconocimiento a estudiantes egresados de la generación 2027.',
       1, 1, NULL, 1),
  (19, 'Inauguración del Semestre Académico 2027-B', 1, '2027-09-23', '09:00:00', 1,
       'Apertura del periodo académico 2027-B y bienvenida a los grupos de nueva generación.',
       1, 1, NULL, 2);

-- ----------------------------------------------------------------------------
-- 7. Relación evento <-> grupo (solo eventos con convocatoria POR_GRUPOS)
-- ----------------------------------------------------------------------------
INSERT INTO `evento_grupo` (`Id_Evento_Grupo`, `Id_Evento`, `Id_Grupo`) VALUES
  (1,  3, 1),
  (2,  3, 7),
  (3,  5, 4),
  (4,  5, 5),
  (5,  5, 6),
  (6,  6, 1),
  (7,  6, 2),
  (8, 10, 8),
  (9, 10, 9),
  (10, 12, 3),
  (11, 12, 7),
  (12, 12, 8),
  (13, 16, 7),
  (14, 16, 8);

-- ----------------------------------------------------------------------------
-- 8. Notificaciones y recordatorios
--    * Los dos primeros mensajes reproducen el formato de RecordatorioScheduler
--      para los eventos próximos 11 y 12, con la fecha leída de `evento`.
--    * Las alertas de cancelación reproducen el formato de EventoController.
--    * Mezcla de Leida = 0 y 1 para probar los filtros del módulo.
-- ----------------------------------------------------------------------------
INSERT INTO `notificacion`
  (`Id_Notificacion`, `Mensaje`, `Fecha_Generacion`, `Leida`, `Id_Evento`) VALUES
  (1, CONCAT('Recordatorio: El evento ''Jornada de Integración Universitaria - Bienvenida'' está próximo a realizarse (Faltan 0 día(s)). Fecha del evento: ',
             (SELECT Fecha FROM evento WHERE Id_Evento = 11), '.'),
      '2026-12-22 08:00:00', 0, 11),
  (2, CONCAT('Recordatorio: El evento ''Taller de Orientación Académica para Nuevos Estudiantes'' está próximo a realizarse (Faltan 1 día(s)). Fecha del evento: ',
             (SELECT Fecha FROM evento WHERE Id_Evento = 12), '.'),
      '2026-12-22 08:00:05', 0, 12),
  (3, 'Alerta del Sistema: El evento ''Torneo Deportivo Interprogramas 2026'' para la fecha 2026-11-21 se registró como CANCELADO debido a: Inhábil: Sábado',
      '2026-11-21 08:15:00', 1, 7),
  (4, 'Alerta del Sistema: El evento ''Feria de Libros de la Comunidad'' para la fecha 2026-12-06 se registró como CANCELADO debido a: Inhábil: Domingo',
      '2026-12-06 10:15:00', 1, 8),
  (5, 'Alerta del Sistema: El evento ''Concierto de Fin de Año 2026'' para la fecha 2026-12-25 se registró como CANCELADO debido a: Día Festivo: Navidad',
      '2026-12-22 09:00:00', 0, 9),
  (6, 'Alerta del Sistema: El evento ''Visita Guiada al Centro de Investigación'' para la fecha 2027-01-15 se registró como CANCELADO debido a: Suspensión por condiciones climáticas',
      '2026-12-22 09:30:00', 0, 10),
  (7, 'Aviso: Se ha publicado el programa académico de la Semana Académica 2027.',
      '2026-12-22 10:00:00', 0, 13),
  (8, 'Aviso: Abierta la convocatoria de proyectos para la Feria de Innovación Tecnológica 2027.',
      '2026-12-22 10:30:00', 1, 14),
  (9, 'Recordatorio: La Ceremonia de Graduación 2027 tendrá transmisión institucional.',
      '2026-12-22 11:00:00', 0, 18),
  (10, 'Aviso: Los proyectos finales TIID se publicaron en la Biblioteca Digital.',
      '2026-12-10 12:00:00', 1, 6);

-- ----------------------------------------------------------------------------
-- 9. Historial de reportes (vista previa de la tabla del módulo Reportes)
--    Nota: Archivo_PDF son rutas de ejemplo; los PDF no se incluyen en el
--    repositorio. Para abrirlos desde «Abrir PDF», genere un reporte real desde
--    la interfaz o coloque un PDF demo en reportes_pdf/ con ese nombre.
-- ----------------------------------------------------------------------------
INSERT INTO `reporte`
  (`Id_Reporte`, `Nombre_Reporte`, `Id_Tipo_Reporte`, `Fecha_Generacion`,
   `Archivo_PDF`, `Id_Usuario`) VALUES
  (1, 'Reporte_Eventos_Demo_2026-12.pdf',    1, '2026-12-15 16:20:00', 'reportes_pdf/Reporte_Eventos_Demo_2026-12.pdf',    1),
  (2, 'Reporte_Internos_Demo_2026-12.pdf',   2, '2026-12-16 10:05:00', 'reportes_pdf/Reporte_Internos_Demo_2026-12.pdf',   2),
  (3, 'Reporte_Externos_Demo_2026-11.pdf',   3, '2026-12-17 12:40:00', 'reportes_pdf/Reporte_Externos_Demo_2026-11.pdf',   1),
  (4, 'Reporte_Eventos_Demo_2027-01.pdf',    1, '2026-12-22 09:45:00', 'reportes_pdf/Reporte_Eventos_Demo_2027-01.pdf',    4);
