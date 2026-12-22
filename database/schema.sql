-- ============================================================================
-- SGECU - Esquema de base de datos (construido a partir del respaldo
-- SGECU_20260901_1857.sql, generado por MariaDB dump 10.20-12.3.3-MariaDB)
-- ============================================================================
-- Motor: MariaDB / MySQL (InnoDB, utf8mb4 / utf8mb4_unicode_ci)
-- Base de datos por defecto: sgecu
--
-- IMPORTANTE:
--   * Ejecutar únicamente sobre una base de datos vacía o recién creada.
--   * Este script NO contiene DROP TABLE ni DROP VIEW para evitar destruir
--     datos existentes por accidente.
--   * Si desea reinstalar desde cero, elimine manualmente la base de datos
--     de pruebas y vuelva a ejecutar este archivo.
--   * No incluye datos personales, contraseñas ni credenciales.
-- ============================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS `sgecu`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `sgecu`;

-- ----------------------------------------------------------------------------
-- Catálogos y tablas padre (sin dependencias de clave foránea)
-- ----------------------------------------------------------------------------

CREATE TABLE `dia_festivo` (
  `id_dia_festivo` int(11) NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(150) NOT NULL,
  `es_recurrente` tinyint(1) NOT NULL DEFAULT 1,
  `mes` int(11) DEFAULT NULL,
  `dia` int(11) DEFAULT NULL,
  `fecha` date DEFAULT NULL,
  PRIMARY KEY (`id_dia_festivo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `estado_evento` (
  `Id_Estado_Evento` tinyint(4) NOT NULL AUTO_INCREMENT,
  `Nombre_Estado` varchar(30) NOT NULL,
  PRIMARY KEY (`Id_Estado_Evento`),
  UNIQUE KEY `Nombre_Estado` (`Nombre_Estado`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `lugar` (
  `Id_Lugar` int(11) NOT NULL AUTO_INCREMENT,
  `Nombre_Lugar` varchar(100) NOT NULL,
  PRIMARY KEY (`Id_Lugar`),
  UNIQUE KEY `Nombre_Lugar` (`Nombre_Lugar`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `motivo_cancelacion` (
  `Id_Motivo` int(11) NOT NULL AUTO_INCREMENT,
  `Tipo_Motivo` enum('Inhábil','Día Festivo','Otro') NOT NULL,
  `Descripcion` varchar(150) NOT NULL,
  PRIMARY KEY (`Id_Motivo`),
  UNIQUE KEY `Descripcion` (`Descripcion`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `programa_educativo` (
  `Id_Programa` int(11) NOT NULL AUTO_INCREMENT,
  `Nombre_Programa` varchar(100) NOT NULL,
  `Siglas` varchar(15) NOT NULL,
  PRIMARY KEY (`Id_Programa`),
  UNIQUE KEY `Siglas` (`Siglas`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `tipo_convocatoria` (
  `Id_Tipo_Convocatoria` tinyint(4) NOT NULL AUTO_INCREMENT,
  `Nombre_Convocatoria` varchar(30) NOT NULL,
  PRIMARY KEY (`Id_Tipo_Convocatoria`),
  UNIQUE KEY `Nombre_Convocatoria` (`Nombre_Convocatoria`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `tipo_evento` (
  `Id_Tipo_Evento` tinyint(4) NOT NULL AUTO_INCREMENT,
  `Nombre_Tipo` varchar(30) NOT NULL,
  PRIMARY KEY (`Id_Tipo_Evento`),
  UNIQUE KEY `Nombre_Tipo` (`Nombre_Tipo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `tipo_reporte` (
  `Id_Tipo_Reporte` int(11) NOT NULL AUTO_INCREMENT,
  `Nombre_Tipo` varchar(50) NOT NULL,
  PRIMARY KEY (`Id_Tipo_Reporte`),
  UNIQUE KEY `Nombre_Tipo` (`Nombre_Tipo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `usuario` (
  `Id_Usuario` int(11) NOT NULL AUTO_INCREMENT,
  `Nombre_Usuario` varchar(30) NOT NULL,
  `Contrasena` varchar(255) NOT NULL,
  `Nombre` varchar(50) NOT NULL,
  `Apellido_Paterno` varchar(50) NOT NULL,
  `Apellido_Materno` varchar(50) DEFAULT NULL,
  `Correo` varchar(100) NOT NULL,
  `Pregunta_Seguridad` varchar(150) NOT NULL,
  `Respuesta_Seguridad` varchar(100) NOT NULL,
  `Rol` enum('ADMINISTRADOR','USUARIO') NOT NULL,
  `Estado` tinyint(1) NOT NULL DEFAULT 1,
  PRIMARY KEY (`Id_Usuario`),
  UNIQUE KEY `Nombre_Usuario` (`Nombre_Usuario`),
  UNIQUE KEY `Correo` (`Correo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Tablas con dependencias de primer nivel
-- ----------------------------------------------------------------------------

CREATE TABLE `grupo` (
  `Id_Grupo` int(11) NOT NULL AUTO_INCREMENT,
  `Nombre_Grupo` varchar(100) NOT NULL,
  `Generacion` year(4) NOT NULL,
  `Id_Programa` int(11) NOT NULL,
  PRIMARY KEY (`Id_Grupo`),
  UNIQUE KEY `uq_grupo` (`Nombre_Grupo`,`Generacion`,`Id_Programa`),
  KEY `fk_grupo_programa` (`Id_Programa`),
  CONSTRAINT `fk_grupo_programa` FOREIGN KEY (`Id_Programa`) REFERENCES `programa_educativo` (`Id_Programa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `evento` (
  `Id_Evento` int(11) NOT NULL AUTO_INCREMENT,
  `Nombre_Evento` varchar(150) NOT NULL,
  `Id_Tipo_Evento` tinyint(4) NOT NULL,
  `Fecha` date NOT NULL,
  `Hora` time NOT NULL,
  `Id_Lugar` int(11) NOT NULL,
  `Descripcion` text DEFAULT NULL,
  `Id_Estado_Evento` tinyint(4) NOT NULL DEFAULT 1,
  `Id_Tipo_Convocatoria` tinyint(4) NOT NULL,
  `Id_Motivo_Cancelacion` int(11) DEFAULT NULL,
  `Id_Usuario` int(11) NOT NULL,
  PRIMARY KEY (`Id_Evento`),
  KEY `idx_fecha` (`Fecha`),
  KEY `idx_tipo` (`Id_Tipo_Evento`),
  KEY `fk_evento_estado` (`Id_Estado_Evento`),
  KEY `fk_evento_convocatoria` (`Id_Tipo_Convocatoria`),
  KEY `fk_evento_lugar` (`Id_Lugar`),
  KEY `fk_evento_motivo` (`Id_Motivo_Cancelacion`),
  KEY `fk_evento_usuario` (`Id_Usuario`),
  CONSTRAINT `fk_evento_convocatoria` FOREIGN KEY (`Id_Tipo_Convocatoria`) REFERENCES `tipo_convocatoria` (`Id_Tipo_Convocatoria`),
  CONSTRAINT `fk_evento_estado` FOREIGN KEY (`Id_Estado_Evento`) REFERENCES `estado_evento` (`Id_Estado_Evento`),
  CONSTRAINT `fk_evento_lugar` FOREIGN KEY (`Id_Lugar`) REFERENCES `lugar` (`Id_Lugar`),
  CONSTRAINT `fk_evento_motivo` FOREIGN KEY (`Id_Motivo_Cancelacion`) REFERENCES `motivo_cancelacion` (`Id_Motivo`),
  CONSTRAINT `fk_evento_tipo_evt` FOREIGN KEY (`Id_Tipo_Evento`) REFERENCES `tipo_evento` (`Id_Tipo_Evento`),
  CONSTRAINT `fk_evento_usuario` FOREIGN KEY (`Id_Usuario`) REFERENCES `usuario` (`Id_Usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Tablas dependientes de evento
-- ----------------------------------------------------------------------------

CREATE TABLE `evento_grupo` (
  `Id_Evento_Grupo` int(11) NOT NULL AUTO_INCREMENT,
  `Id_Evento` int(11) NOT NULL,
  `Id_Grupo` int(11) NOT NULL,
  PRIMARY KEY (`Id_Evento_Grupo`),
  UNIQUE KEY `uq_evento_grupo` (`Id_Evento`,`Id_Grupo`),
  KEY `fk_eg_grupo` (`Id_Grupo`),
  CONSTRAINT `fk_eg_evento` FOREIGN KEY (`Id_Evento`) REFERENCES `evento` (`Id_Evento`) ON DELETE CASCADE,
  CONSTRAINT `fk_eg_grupo` FOREIGN KEY (`Id_Grupo`) REFERENCES `grupo` (`Id_Grupo`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `notificacion` (
  `Id_Notificacion` int(11) NOT NULL AUTO_INCREMENT,
  `Mensaje` text NOT NULL,
  `Fecha_Generacion` datetime NOT NULL DEFAULT current_timestamp(),
  `Leida` tinyint(1) NOT NULL DEFAULT 0,
  `Id_Evento` int(11) NOT NULL,
  PRIMARY KEY (`Id_Notificacion`),
  KEY `fk_notificacion_evento` (`Id_Evento`),
  CONSTRAINT `fk_notificacion_evento` FOREIGN KEY (`Id_Evento`) REFERENCES `evento` (`Id_Evento`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `reporte` (
  `Id_Reporte` int(11) NOT NULL AUTO_INCREMENT,
  `Nombre_Reporte` varchar(100) NOT NULL,
  `Id_Tipo_Reporte` int(11) NOT NULL,
  `Fecha_Generacion` datetime NOT NULL DEFAULT current_timestamp(),
  `Archivo_PDF` varchar(250) NOT NULL,
  `Id_Usuario` int(11) NOT NULL,
  PRIMARY KEY (`Id_Reporte`),
  KEY `fk_reporte_tipo` (`Id_Tipo_Reporte`),
  KEY `fk_reporte_usuario` (`Id_Usuario`),
  CONSTRAINT `fk_reporte_tipo` FOREIGN KEY (`Id_Tipo_Reporte`) REFERENCES `tipo_reporte` (`Id_Tipo_Reporte`),
  CONSTRAINT `fk_reporte_usuario` FOREIGN KEY (`Id_Usuario`) REFERENCES `usuario` (`Id_Usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- Vista utilizada por EventoDAO (mismas columnas y joins que el respaldo)
-- Nota: se usa SQL SECURITY INVOKER para no fijar DEFINER=`root`@`localhost`.
-- ----------------------------------------------------------------------------

CREATE OR REPLACE ALGORITHM=UNDEFINED SQL SECURITY INVOKER VIEW `vista_eventos_completos` AS
SELECT
    `e`.`Id_Evento` AS `Id_Evento`,
    `e`.`Nombre_Evento` AS `Nombre_Evento`,
    `te`.`Nombre_Tipo` AS `Tipo_Evento`,
    `e`.`Fecha` AS `Fecha`,
    `e`.`Hora` AS `Hora`,
    `l`.`Nombre_Lugar` AS `Lugar`,
    `e`.`Descripcion` AS `Descripcion`,
    `ee`.`Nombre_Estado` AS `Estado_Evento`,
    `tc`.`Nombre_Convocatoria` AS `Tipo_Convocatoria`,
    `mc`.`Descripcion` AS `Motivo_Cancelacion`,
    `e`.`Id_Usuario` AS `Id_Usuario`,
    `u`.`Nombre_Usuario` AS `Nombre_Usuario`
FROM `evento` `e`
JOIN `tipo_evento` `te` ON (`e`.`Id_Tipo_Evento` = `te`.`Id_Tipo_Evento`)
JOIN `estado_evento` `ee` ON (`e`.`Id_Estado_Evento` = `ee`.`Id_Estado_Evento`)
JOIN `tipo_convocatoria` `tc` ON (`e`.`Id_Tipo_Convocatoria` = `tc`.`Id_Tipo_Convocatoria`)
JOIN `lugar` `l` ON (`e`.`Id_Lugar` = `l`.`Id_Lugar`)
LEFT JOIN `motivo_cancelacion` `mc` ON (`e`.`Id_Motivo_Cancelacion` = `mc`.`Id_Motivo`)
JOIN `usuario` `u` ON (`e`.`Id_Usuario` = `u`.`Id_Usuario`);
