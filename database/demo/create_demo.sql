-- ============================================================================
-- SGECU - Creación de la base de datos de demostración `sgecu_demo`
-- ============================================================================
-- Propósito:
--   Crear únicamente la base de datos aislada `sgecu_demo`, sin tocar `sgecu`.
--
-- Diseño:
--   NO se duplica el DDL de database/schema.sql. El esquema se reutiliza
--   importando una copia temporal de ese archivo con el nombre de la base
--   sustituido (`sgecu` -> `sgecu_demo`), seguido de database/seed.sql.
--   Ejecutar database/schema.sql tal cual NO es seguro si `sgecu` ya existe,
--   porque contiene `USE `sgecu`` y `CREATE TABLE` sin IF NOT EXISTS.
--
-- Secuencia completa (comandos exactos para PowerShell en database/demo/README.md):
--   1. Importar este archivo (crea solo `sgecu_demo`).
--   2. Importar copia temporal de database/schema.sql con `sgecu_demo`.
--   3. Importar database/seed.sql con --database=sgecu_demo.
--   4. Importar database/demo/seed_demo.sql con --database=sgecu_demo.
--
-- Este archivo NO contiene DROP, DELETE ni TRUNCATE.
-- ============================================================================

SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS `sgecu_demo`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE `sgecu_demo`;

SELECT DATABASE() AS base_activa, VERSION() AS motor;
