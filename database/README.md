# Base de datos de SGECU

Scripts reproducibles para crear la base de datos **desde cero**, derivados del
análisis del respaldo `SGECU_20260901_1857.sql` (sin modificar ni publicar ese
respaldo, ya que contiene datos personales y contraseñas en texto plano).

| Archivo | Función |
|---|---|
| `schema.sql` | Crea la base de datos `sgecu`, las 14 tablas, sus claves, índices, restricciones y la vista `vista_eventos_completos`. |
| `seed.sql` | Inserta únicamente catálogos públicos necesarios (estados, tipos, motivos, días festivos y programas educativos). **No crea usuarios.** |

## 1. Motor de base de datos requerido

- **Motor:** MariaDB. **No se ha probado sobre MySQL**; el uso de MySQL 8.0 requiere
  ajustes y revisión de limitaciones (ver sección 8).
- **Motor de almacenamiento:** InnoDB (obligatorio: el esquema usa claves foráneas).
- **Juego de caracteres:** `utf8mb4`, collation `utf8mb4_unicode_ci`.
- **Respaldo de referencia:** generado por `MariaDB dump 10.20-12.3.3-MariaDB` sobre
  `Server version 12.3.3-MariaDB` (`Host: localhost`, `Database: SGECU`).

### Versión recomendada

**MariaDB 12.3.x** (mismo motor/versión del respaldo y único entorno validado:
`MariaDB 12.3.3-MariaDB`). Otras versiones de MariaDB y **MySQL 8.0 no han sido
probadas**: en MySQL 8 con `ONLY_FULL_GROUP_BY` activo falla una consulta de
reportes (ver sección 8).

El conector Java incluido es MySQL Connector/J 9.6.0.

## 2. Creación de la base de datos

`schema.sql` incluye la creación de la base de datos:

```sql
CREATE DATABASE IF NOT EXISTS `sgecu`
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE `sgecu`;
```

Por lo tanto **no es necesario** ejecutar `CREATE DATABASE` manualmente. Si desea
usar otro nombre, cambie `sgecu` en `CREATE DATABASE` y `USE` de `schema.sql`
y ajuste `sgecu.db.url` / `sgecu.db.name` en la configuración de Java.

> **Precaución:** ejecute `schema.sql` solo sobre una base de datos vacía o recién
> creada. El script no contiene `DROP TABLE` ni `DROP VIEW` para evitar borrar
> datos existentes por accidente; si la tabla ya existe, la creación fallará.

## 3. Ejecución de `schema.sql`

Desde la raíz del proyecto ( PowerShell o cmd ), con `mysql.exe` en el `PATH`:

```powershell
mysql -u root -p --default-character-set=utf8mb4 -e "SOURCE database/schema.sql"
```

Alternativa mediante redirección (en PowerShell usar `cmd /c` porque `<` está reservado):

```powershell
cmd /c 'mysql -u root -p --default-character-set=utf8mb4 < database\schema.sql'
```

Si MariaDB está instalado en la ruta habitual de Windows:

```powershell
& 'C:\Program Files\MariaDB 12.3\bin\mysql.exe' -u root -p --default-character-set=utf8mb4 -e "SOURCE database/schema.sql"
```

> Use `-p` sin escribir la contraseña en la línea de comandos: el cliente la
> solicitará de forma interactiva. No guarde contraseñas en scripts ni en el repo.

## 4. Ejecución de `seed.sql`

`seed.sql` **no incluye `USE`** para poder aplicarse a cualquier nombre de base de
datos; indique el destino con `--database`:

```powershell
mysql -u root -p --database=sgecu --default-character-set=utf8mb4 -e "SOURCE database/seed.sql"
```

O por redirección:

```powershell
cmd /c 'mysql -u root -p --database=sgecu --default-character-set=utf8mb4 < database\seed.sql'
```

Ejecutar **después** de `schema.sql` y una sola vez sobre la base recién creada
(no tiene `INSERT IGNORE`: si los catálogos ya existen, fallará para evitar duplicados).

### Inicialización segura del administrador (paso manual obligatorio)

`seed.sql` excluye deliberadamente la tabla `usuario` porque el respaldo contiene
nombres, correos, contraseñas y respuestas de seguridad reales en texto plano.
**La aplicación no puede iniciar sesión hasta crear un usuario administrador**, y
esa contraseña debe elegirla el propietario en su entorno local, nunca en el repo.

Ejemplo (reemplace los valores entre corchetes; no los deje por defecto):

```sql
USE `sgecu`;
INSERT INTO `usuario`
  (`Nombre_Usuario`, `Contrasena`, `Nombre`, `Apellido_Paterno`, `Apellido_Materno`,
   `Correo`, `Pregunta_Seguridad`, `Respuesta_Seguridad`, `Rol`, `Estado`)
VALUES
  ('[USUARIO_ADMIN]', '[CONTRASENA_UNICA_Y_SECRETA]', '[NOMBRE]', '[APELLIDO]', NULL,
   '[CORREO_DEL_ADMIN]', '[PREGUNTA]', '[RESPUESTA]', 'ADMINISTRADOR', 1);
```

Notas:

- `SesionUsuario.esAdmin()` requiere un `Rol` que contenga `ADMIN`; usar `ADMINISTRADOR`.
- `Estado = 1` habilita la cuenta; `UsuarioDAO.iniciarSesion()` filtra `Estado = 1`.
- `Nombre_Usuario` y `Correo` son `UNIQUE`.
- `UsuarioDAO` compara `Contrasena` en texto plano (limitación actual del sistema,
  ver sección 8). Hasta migrar a hashing (por ejemplo BCrypt/Argon2), use una
  contraseña larga y exclusiva de este sistema y una cuenta de BD de MySQL/MariaDB
  con permisos mínimos sobre `sgecu`.
- **No publique** `SGECU_20260901_1857.sql` ni `config/application.properties` en GitHub.

## 5. Configuración de la conexión con Java

La aplicación resuelve la configuración en este orden:

1. Propiedades del sistema (`-Dsgecu.db.url=...`, `-Dsgecu.db.user=...`, `-Dsgecu.db.password=...`).
2. Variables de entorno (`SGECU_DB_URL`, `SGECU_DB_USER`, `SGECU_DB_PASSWORD`, `SGECU_DB_NAME`, `SGECU_RESPALDOS_DIR`).
3. `config/application.properties` (classpath o directorio de trabajo).
4. Valores por defecto (solo desarrollo local): `jdbc:mysql://localhost:3306/sgecu`,
   usuario `root`, contraseña vacía, directorio `C:\SGECU\Respaldos`.
   **No utilice `root` sin contraseña en instalaciones reales.**

Cree una cuenta dedicada con permisos mínimos sobre `sgecu` para ejecutar la
aplicación (los comandos `root -p` de las secciones 3 y 4 son solo para la
provisión inicial del esquema):

```sql
CREATE USER 'sgecu_app'@'localhost' IDENTIFIED BY '[CONTRASENA_UNICA_Y_SECRETA]';
GRANT SELECT, INSERT, UPDATE, DELETE ON `sgecu`.* TO 'sgecu_app'@'localhost';
-- Solo si usará respaldos/restauración desde la interfaz:
GRANT LOCK TABLES, SHOW VIEW, EVENT, TRIGGER ON `sgecu`.* TO 'sgecu_app'@'localhost';
FLUSH PRIVILEGES;
```

Pasos recomendados:

```powershell
Copy-Item config\application.properties.example config\application.properties
```

Edite `config/application.properties` con los valores reales de su entorno:

```properties
sgecu.db.url=jdbc:mysql://localhost:3306/sgecu
sgecu.db.user=USUARIO_BD
sgecu.db.password=CONTRASENA_BD
sgecu.db.name=sgecu
sgecu.respaldos.dir=C:/SGECU/Respaldos
```

`config/application.properties` está excluido por `.gitignore`. Como alternativa sin
archivo, puede pasar los valores por entorno o propiedades:

```powershell
java -Dsgecu.db.user=mi_usuario -Dsgecu.db.password=mi_clave -jar dist\PROTOTIPO.jar
```

La URL JDBC acepta parámetros estándar de Connector/J, por ejemplo
`jdbc:mysql://localhost:3306/sgecu?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true`.
Si la cuenta de BD usa `caching_sha2_password` (MySQL 8), asegúrese de que el
conector incluido (9.6.0) puede autenticar o configure el usuario acorde.

Para las funciones de respaldo/restauración desde la interfaz, `mysql.exe` y
`mysqldump.exe` deben estar en el `PATH` y la cuenta de BD debe tener permisos
de volcado/importación.

## 6. Comprobación de la instalación

Verifique tablas, vista y catálogos:

```sql
USE `sgecu`;

-- Debe devolver 14 tablas base
SELECT COUNT(*) AS tablas
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'sgecu' AND TABLE_TYPE = 'BASE TABLE';

-- Debe devolver 1 vista
SELECT COUNT(*) AS vistas
FROM information_schema.VIEWS
WHERE TABLE_SCHEMA = 'sgecu';

-- Debe devolver 12 claves foráneas
SELECT COUNT(*) AS foreign_keys
FROM information_schema.KEY_COLUMN_USAGE
WHERE TABLE_SCHEMA = 'sgecu' AND REFERENCED_TABLE_NAME IS NOT NULL;

-- Catálogos cargados por seed.sql
SELECT 'estado_evento' AS tabla, COUNT(*) AS filas FROM estado_evento
UNION ALL SELECT 'tipo_evento', COUNT(*) FROM tipo_evento
UNION ALL SELECT 'tipo_convocatoria', COUNT(*) FROM tipo_convocatoria
UNION ALL SELECT 'tipo_reporte', COUNT(*) FROM tipo_reporte
UNION ALL SELECT 'motivo_cancelacion', COUNT(*) FROM motivo_cancelacion
UNION ALL SELECT 'programa_educativo', COUNT(*) FROM programa_educativo
UNION ALL SELECT 'dia_festivo', COUNT(*) FROM dia_festivo;

-- Vista usada por EventoDAO (sin errores; vacía hasta crear eventos)
SELECT * FROM vista_eventos_completos LIMIT 5;
```

Valores esperados: `14` tablas, `1` vista, `12` FKs y
`3 / 2 / 2 / 3 / 2 / 4 / 23` filas respectivamente; `usuario`, `evento`,
`grupo`, `lugar`, `notificacion`, `evento_grupo` y `reporte` inician vacías.

Comprobación desde la aplicación:

1. Arrancar `java -jar dist\PROTOTIPO.jar`: si la conexión falla, el arranque
   termina con código `1` y un mensaje explícito.
2. Iniciar sesión con el administrador creado manualmente.
3. Crear un lugar y un evento de prueba; verificar que aparece en la tabla de
   eventos (usa `vista_eventos_completos`) y en reportes.
4. Generar un reporte PDF y comprobar el historial.

## 7. Estructura creada

14 tablas: `dia_festivo`, `estado_evento`, `evento`, `evento_grupo`, `grupo`,
`lugar`, `motivo_cancelacion`, `notificacion`, `programa_educativo`, `reporte`,
`tipo_convocatoria`, `tipo_evento`, `tipo_reporte`, `usuario`.

Relaciones principales (12 FKs):

- `grupo.Id_Programa` → `programa_educativo.Id_Programa` (`RESTRICT`).
- `evento` → `tipo_evento`, `estado_evento`, `tipo_convocatoria`, `lugar`,
  `motivo_cancelacion` (nullable) y `usuario`, todos `RESTRICT`.
- `evento_grupo` → `evento` y `grupo`, ambos `ON DELETE CASCADE`.
- `notificacion.Id_Evento` → `evento.Id_Evento` (`ON DELETE CASCADE`).
- `reporte` → `tipo_reporte` y `usuario` (`RESTRICT`).

Vista: `vista_eventos_completos` (12 columnas; join de `evento` con sus catálogos
y `usuario`, `motivo_cancelacion` con `LEFT JOIN`). Se define con
`SQL SECURITY INVOKER` en lugar del `DEFINER='root'@'localhost'` del respaldo,
para no depender de un usuario local concreto al importar en otro equipo.

No existen procedimientos almacenados, funciones ni triggers en el respaldo,
por lo que tampoco se generan.

## 8. Problemas conocidos y requisitos adicionales

1. **Contraseñas en texto plano:** `UsuarioDAO` guarda y compara `Contrasena` y
   `Respuesta_Seguridad` sin hash. Por eso `seed.sql` no incluye usuarios y el
   administrador debe crearse manualmente. Corregirlo exige cambiar el esquema y
   la autenticación; no se ha modificado sin autorización.
2. **MySQL 8 no probado y `ONLY_FULL_GROUP_BY`:** `ReporteDAO.obtenerEventosParaReporte()`
   usa `GROUP BY e.id_evento` seleccionando columnas no agregadas. Funciona en
   MariaDB 12.3.3 (validado); en MySQL 8 con `ONLY_FULL_GROUP_BY` activo esa
   consulta falla y no se ha verificado su funcionamiento ni con el modo relajado.
3. **Nombres de columna en minúsculas en `ReporteDAO.listarHistorial()`:** usa
   `u.nombre` y `u.id_usuario` mientras la tabla define `Nombre` e `Id_Usuario`.
   Funciona en MariaDB porque no distingue mayúsculas en nombres de columna.
4. **`notificacion.Id_Evento` es `NOT NULL`** en el esquema, pero
   `NotificacionDAO.insertarAlertaAutomatica()` declara el parámetro como nullable
   (`setNull` si llegara `-1`). Todos los llamadores actuales pasan un ID válido;
   no se alteró el esquema del respaldo.
5. **Días festivos móviles:** `seed.sql` incluye fechas concretas para 2026-2028.
   Para años posteriores, agregue filas con `es_recurrente = 0`, `mes = NULL`,
   `dia = NULL` y la `fecha` correspondiente; los días fijos (`es_recurrente = 1`)
   se calculan automáticamente para cualquier año.
6. **Restricciones de borrado:** no se pueden eliminar registros de catálogos ni
   de `usuario` mientras existan `evento`, `grupo` o `reporte` que los referencien.
   `evento_grupo` y `notificacion` sí se eliminan en cascada al borrar su `evento`.
7. **Respaldos de la aplicación:** `RespaldoController` usa `mysqldump`/`mysql`
   con `--defaults-extra-file` (archivo `.cnf` temporal). Verifique que el usuario
   de BD configurado tenga permisos acordes y que el directorio de respaldos exista.
8. **No ejecutar el respaldo original en un repo público:**
   `SGECU_20260901_1857.sql` contiene datos reales (personales y credenciales en
   texto plano); manténgalo fuera de GitHub y use `schema.sql` + `seed.sql`.

## 9. Validación realizada

Los scripts se ejecutaron sobre bases de datos aisladas de prueba creadas
exclusivamente para verificación (`MariaDB 12.3.3-MariaDB`), sin tocar `SGECU`
ni ninguna base con datos reales, y esas bases de prueba fueron eliminadas al
finalizar:

- `schema.sql`: ejecución sin errores (14 tablas, 1 vista, 12 FKs).
- `seed.sql`: ejecución posterior sin errores; codificación UTF-8 verificada.
- Consultas representativas de `CatalogoDAO`, `DiaFestivoDAO`, `EventoDAO`,
  `ReporteDAO` y `NotificacionDAO`: sintaxis y resultados válidos.
- Inserción de un evento ficticio con `vista_eventos_completos`: correcta.
- Restricciones: rechazo de FK inexistente (`ERROR 1452`), duplicado en clave
  única (`ERROR 1062`) y valor fuera de `enum` (`ERROR 1265`).
- Comparación estática del DDL contra el respaldo: las 14 definiciones de tabla
  coinciden (solo se omiten los valores `AUTO_INCREMENT` del momento del dump);
  la vista conserva columnas y joins y cambia únicamente `DEFINER` por
  `SQL SECURITY INVOKER`.

No se ejecutaron pruebas funcionales de la interfaz (login/CRUD/PDF/respaldos)
porque requieren credenciales y un administrador configurados en el entorno del
propietario.
