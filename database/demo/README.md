# Base de datos de demostración `sgecu_demo`

Conjunto de datos **100% ficticios** para recorrer los módulos de SGECU y
capturar pantallas para un portafolio, sin tocar la base original `sgecu` ni
utilizar información del respaldo `SGECU_20260901_1857.sql`.

| Archivo | Propósito |
|---|---|
| `create_demo.sql` | Crea únicamente la base `sgecu_demo` (`utf8mb4` / `utf8mb4_unicode_ci`). |
| `seed_demo.sql` | Inserta los registros ficticios: usuarios, programas, grupos, lugares, motivos, eventos, `evento_grupo`, notificaciones e historial de reportes. |

El esquema y los catálogos base **no se duplican**: se reutilizan
`database/schema.sql` y `database/seed.sql` mediante importación documentada.

> **Motor validado:** MariaDB 12.3.3 (igual que el resto del proyecto).
> MySQL 8 no ha sido probado y presenta la limitación `ONLY_FULL_GROUP_BY`
> descrita en `database/README.md`.

## 1. Reglas de seguridad

- Nunca ejecute `database/schema.sql` tal cual si `sgecu` ya existe: contiene
  `USE \`sgecu\`` y `CREATE TABLE` sin `IF NOT EXISTS`.
- Nunca ejecute estos scripts con `--database=sgecu`. Todos los comandos de
  abajo apuntan explícitamente a `sgecu_demo`.
- No reutilice las contraseñas ni las respuestas de seguridad de aquí en una
  instalación real: `UsuarioDAO` almacena y compara contraseñas en **texto
  plano** (limitación conocida de la implementación actual).
- Todos los correos usan el dominio reservado `example.com`.

## 2. Creación paso a paso (PowerShell / MariaDB 12.3)

Se supone que `mysql.exe` está en `C:\Program Files\MariaDB 12.3\bin\mysql.exe`
y que se ejecuta desde la raíz del proyecto. Sustituya `<usuario>` por su
cuenta de administración local de MariaDB (por ejemplo `root -p`).

### Paso 1 — Crear la base aislada

```powershell
& 'C:\Program Files\MariaDB 12.3\bin\mysql.exe' -u <usuario> -p `
  -e "SOURCE $((Resolve-Path 'database\demo\create_demo.sql').Path.Replace('\','/'))"
```

### Paso 2 — Importar el esquema existente adaptado a `sgecu_demo`

Se genera una **copia temporal** de `database/schema.sql` en `%TEMP%` donde
solo se sustituye el nombre de la base. El archivo original no se modifica:

```powershell
$sql = Get-Content -Raw -Encoding UTF8 'database\schema.sql'
$sql = $sql.Replace('CREATE DATABASE IF NOT EXISTS `sgecu`', 'CREATE DATABASE IF NOT EXISTS `sgecu_demo`')
$sql = $sql.Replace('USE `sgecu`;', 'USE `sgecu_demo`;')
$tmp = Join-Path $env:TEMP 'sgecu_demo_schema.sql'
[System.IO.File]::WriteAllText($tmp, $sql, (New-Object System.Text.UTF8Encoding($false)))
& 'C:\Program Files\MariaDB 12.3\bin\mysql.exe' -u <usuario> -p --default-character-set=utf8mb4 -e "SOURCE $($tmp.Replace('\','/'))"
Remove-Item $tmp
```

### Paso 3 — Importar catálogos base (`seed.sql`)

`database/seed.sql` no contiene `USE` ni `CREATE DATABASE`, por lo que es
seguro indicar la base en la línea de comandos:

```powershell
& 'C:\Program Files\MariaDB 12.3\bin\mysql.exe' -u <usuario> -p `
  --default-character-set=utf8mb4 --database=sgecu_demo `
  -e "SOURCE $((Resolve-Path 'database\seed.sql').Path.Replace('\','/'))"
```

### Paso 4 — Importar los datos ficticios de demostración

```powershell
& 'C:\Program Files\MariaDB 12.3\bin\mysql.exe' -u <usuario> -p `
  --default-character-set=utf8mb4 --database=sgecu_demo `
  -e "SOURCE $((Resolve-Path 'database\demo\seed_demo.sql').Path.Replace('\','/'))"
```

### Comprobación rápida

```powershell
& 'C:\Program Files\MariaDB 12.3\bin\mysql.exe' -u <usuario> -p --database=sgecu_demo -e @"
SELECT 'usuario' AS tabla, COUNT(*) AS filas FROM usuario
UNION ALL SELECT 'programa_educativo', COUNT(*) FROM programa_educativo
UNION ALL SELECT 'grupo', COUNT(*) FROM grupo
UNION ALL SELECT 'lugar', COUNT(*) FROM lugar
UNION ALL SELECT 'motivo_cancelacion', COUNT(*) FROM motivo_cancelacion
UNION ALL SELECT 'evento', COUNT(*) FROM evento
UNION ALL SELECT 'evento_grupo', COUNT(*) FROM evento_grupo
UNION ALL SELECT 'notificacion', COUNT(*) FROM notificacion
UNION ALL SELECT 'reporte', COUNT(*) FROM reporte
UNION ALL SELECT 'vista_eventos_completos', COUNT(*) FROM vista_eventos_completos;
"@
```

Valores esperados tras los 4 pasos:

| Tabla / vista | Filas |
|---|---:|
| `estado_evento` | 3 |
| `tipo_evento` | 2 |
| `tipo_convocatoria` | 2 |
| `tipo_reporte` | 3 |
| `motivo_cancelacion` | 4 |
| `programa_educativo` | 6 |
| `dia_festivo` | 23 |
| `lugar` | 7 |
| `usuario` | 5 |
| `grupo` | 10 |
| `evento` | 19 |
| `evento_grupo` | 14 |
| `notificacion` | 10 |
| `reporte` | 4 |
| `vista_eventos_completos` | 19 |

## 3. Usuarios de demostración

Contraseñas **temporales de demostración**, en texto plano por la
implementación actual de `UsuarioDAO`:

| Usuario | Contraseña | Rol | Estado | Correo |
|---|---|---|---|---|
| `admin.demo` | `DemoAdmin2027!` | `ADMINISTRADOR` | Activo | `valeria.rios@example.com` |
| `coord.demo` | `DemoCoord2027!` | `USUARIO` | Activo | `mateo.salas@example.com` |
| `docente.demo` | `DemoDocente2027!` | `USUARIO` | Activo | `lucia.paredes@example.com` |
| `eventos.demo` | `DemoEventos2027!` | `USUARIO` | Activo | `diego.cordero@example.com` |
| `inactivo.demo` | `DemoInactivo2027!` | `USUARIO` | Inactivo (`Estado = 0`) | `sofia.carrasco@example.com` |

Inicie sesión con `admin.demo` para acceder a **Reportes**, **Respaldo** y
**Usuarios**; con `coord.demo` se puede comprobar el bloqueo de esas secciones
para el rol `USUARIO`. Las respuestas de seguridad también son ficticias y se
encuentran en `seed_demo.sql`.

## 4. Conectar SGECU a `sgecu_demo`

No modifique el código Java. `ConfiguracionBD` resuelve la conexión en este
orden: propiedades del sistema → variables de entorno → `config/application.properties`
→ valores por defecto (`sgecu`).

### Opción A — Argumentos de ejecución (recomendado para alternar entre bases)

```powershell
java -Dsgecu.db.url="jdbc:mysql://localhost:3306/sgecu_demo" `
     -Dsgecu.db.name=sgecu_demo `
     -Dsgecu.db.user=mi_usuario_dedicado `
     -Dsgecu.db.password=mi_clave `
     -jar dist\PROTOTIPO.jar
```

### Opción B — Variables de entorno

```powershell
$env:SGECU_DB_URL = 'jdbc:mysql://localhost:3306/sgecu_demo'
$env:SGECU_DB_NAME = 'sgecu_demo'
$env:SGECU_DB_USER = 'mi_usuario_dedicado'
$env:SGECU_DB_PASSWORD = 'mi_clave'
java -jar dist\PROTOTIPO.jar
```

### Opción C — Archivo local ignorado por Git

```powershell
Copy-Item config\application.properties.example config\application.properties
```

Edite `config/application.properties` con `sgecu.db.url=jdbc:mysql://localhost:3306/sgecu_demo`,
`sgecu.db.name=sgecu_demo` y la cuenta dedicada. **No use `root` sin
contraseña en instalaciones reales** y nunca publique ese archivo (está en
`.gitignore`).

Para permisos mínimos de la cuenta de aplicación, consulte la sección 3 de
`database/README.md` (sustituyendo `sgecu` por `sgecu_demo` si solo usará la
demo).

## 5. Cobertura de módulos

- **Panel principal:** 19 eventos (13 internos, 6 externos), 6 alertas no leídas
  y próximos eventos en agenda.
- **Eventos:** filtros `TODOS` / `INTERNO` / `EXTERNO`, búsqueda por texto,
  detalle de convocatorias `POR_GRUPOS` y estados `PROGRAMADO` / `REALIZADO` /
  `CANCELADO` con motivos.
- **Programas y grupos:** 6 programas y 10 grupos vinculados; `evento_grupo`
  relaciona grupos con 6 eventos de convocatoria por grupos.
- **Calendario:** 23 días festivos de `seed.sql` más los eventos del modelo.
- **Notificaciones:** 10 registros con mensajes de recordatorio y alertas de
  cancelación, mezcla de leídas y no leídas.
- **Reportes:** 19 eventos para vista previa y filtros por tipo/rango de fechas,
  más 4 filas de historial.
- **Usuarios:** 2 roles y 1 cuenta inactiva.
- **Respaldo:** requiere `mysqldump`/`mysql` en el `PATH` y permisos de la
  cuenta configurada; no se probó en esta validación de datos.

## 6. Reejecución segura

Los scripts no contienen `DROP`, `DELETE` ni `TRUNCATE` y usan IDs explícitos,
por lo que **no deben ejecutarse dos veces seguidas** sin reiniciar la base
(produirían error 1062 de duplicado). Para reiniciar solo la demostración:

1. Confirme que trabaja sobre la base correcta y que no necesita capturas
   actuales: `SELECT DATABASE();`
2. Elimine **únicamente** `sgecu_demo`:
   `DROP DATABASE IF EXISTS \`sgecu_demo\`;`
   **Nunca ejecute `DROP DATABASE sgecu`.**
3. Repita los pasos 1 a 4 de la sección 2.

También puede cambiar el nombre de la base de demostración (por ejemplo
`sgecu_demo2`) en los pasos 1 y 2, ajustando `sgecu.db.url` y `sgecu.db.name`;
no afecta a `sgecu_demo` ni a `sgecu`.

## 7. Limitaciones conocidas

- Las contraseñas y respuestas de seguridad se almacenan en texto plano porque
  ese es el comportamiento actual de `UsuarioDAO`; son únicamente credenciales
  temporales de demostración.
- Los eventos 11 y 12 calculan su fecha con `CURDATE()` al ejecutar
  `seed_demo.sql` para caer en día hábil; si se ejecuta el script cerca de un
  día festivo del catálogo, `EventoController` podría cancelarlos al editarlos.
  El resto de las fechas son fijas y fueron comprobadas contra `dia_festivo`.
- Las rutas de `Archivo_PDF` en `reporte` son de ejemplo: los PDF no existen en
  disco hasta generarlos desde el módulo **Reportes**; «Abrir PDF» sobre esas
  filas mostrará un aviso de archivo no encontrado.
- La validación realizada cubre la creación del esquema, inserciones,
  integridad referencial, vista y consultas equivalentes a los DAO. **No se
  ejecutó la interfaz gráfica completa** (login, CRUD, generación de PDF,
  respaldos) sobre esta base; eso requiere configurar la conexión Java con una
  cuenta de BD del propietario.
