# SGECU — Sistema de Gestión de Eventos

Aplicación de escritorio Java Swing para la gestión de eventos, programas educativos, grupos, usuarios, notificaciones y respaldos de base de datos.

El proyecto conserva una arquitectura **MVC** clásica: vistas Swing, controladores que coordinan la interacción y modelos/DAO para los datos. La capa de persistencia utiliza MySQL Connector/J y todas las consultas parametrizables usan `PreparedStatement`.

## Estado actual

| Aspecto | Valor |
|---|---|
| Lenguaje | Java 17 |
| UI | Swing (NetBeans GUI builder / código manual) |
| Build | NetBeans + Ant (`build.xml`, `nbproject/`) |
| Base de datos | MariaDB 12.3.3 (validado); MySQL 8 no probado |
| Dependencias | MySQL Connector/J 9.6.0, LGoodDatePicker 11.2.1, iTextPDF 5.5.13.3 |
| Pruebas automáticas | No existen en el repositorio |

## Requisitos

- JDK 17 o superior (el JAR generado contiene clases con versión 61 = Java 17).
- **MariaDB 12.3.x** en ejecución, con la base de datos `sgecu` instalada mediante `database/schema.sql` y `database/seed.sql`. Es el único motor/versión validado. **MySQL 8 no ha sido probado** y presenta una limitación conocida con `ONLY_FULL_GROUP_BY` en los reportes; consulte `database/README.md`.
- NetBeans (opcional) o Ant. NetBeans incluye Ant en `C:\Program Files\netbeans\extide\ant\bin\ant.bat`.
- `mysqldump` y `mysql` en el `PATH` solo si se van a usar las funciones de respaldo/restauración.

> El esquema completo (14 tablas y 1 vista) y los catálogos iniciales están en `database/`. Consulte **`database/README.md`** para la instalación detallada, comprobación y problemas conocidos.

## Estructura

```text
src/prototipo/
├── Main.java              Punto de entrada; valida BD y carga el modelo en segundo plano
├── controller/            Coordinan vista, modelo y DAO; contienen la lógica de la app
├── model/                 Records y SistemaModel (sin dependencias Swing)
├── view/                  Formularios y componentes visuales (sin SQL)
├── dao/                   Acceso a datos con PreparedStatement
├── database/              Configuración y fábrica de conexiones
├── scheduler/             Recordatorios periódicos con SwingWorker + EDT
└── util/                  PDF, sesión, tema visual y helper de tareas en segundo plano
lib/                       JARs vendorizados para un build reproducible
config/                    Plantilla de configuración (sin credenciales reales)
database/                  schema.sql, seed.sql y README.md de instalación de BD
docs/                      Informe técnico de auditoría y refactorización
dist/script.iss            Fuente del instalador Inno Setup (se conserva)
```

## Instalación y configuración de base de datos

### 1. Crear esquema y catálogos

Desde la raíz del proyecto (con `mysql.exe` en el `PATH`):

```powershell
mysql -u root -p --default-character-set=utf8mb4 -e "SOURCE database/schema.sql"
mysql -u root -p --database=sgecu --default-character-set=utf8mb4 -e "SOURCE database/seed.sql"
```

`schema.sql` crea la base de datos `sgecu` (InnoDB, `utf8mb4_unicode_ci`), las 14
tablas, sus claves foráneas/índices y la vista `vista_eventos_completos`.
`seed.sql` carga únicamente catálogos públicos (estados, tipos, motivos, días
festivos y programas educativos). Ejecutar en ese orden y sobre una BD vacía.

### 2. Crear el administrador inicial (manual)

`seed.sql` **no incluye usuarios** para no publicar información personal ni
contraseñas del respaldo. Antes de iniciar sesión, cree un administrador con
una contraseña elegida por usted (`Rol='ADMINISTRADOR'`, `Estado=1`); el
procedimiento está documentado en `database/README.md`.

### 3. Usar un usuario dedicado con permisos mínimos (obligatorio en instalaciones reales)

Los comandos de creación del esquema se muestran con `root -p` solo para la
provisión inicial. **No configure la aplicación con `root` ni con contraseña
vacía**: cree una cuenta exclusiva para SGECU con permisos limitados a esa base:

```sql
CREATE USER 'sgecu_app'@'localhost' IDENTIFIED BY '[CONTRASENA_UNICA_Y_SECRETA]';
GRANT SELECT, INSERT, UPDATE, DELETE ON `sgecu`.* TO 'sgecu_app'@'localhost';
-- Solo si va a usar respaldos/restauración desde la interfaz:
GRANT LOCK TABLES, SHOW VIEW, EVENT, TRIGGER ON `sgecu`.* TO 'sgecu_app'@'localhost';
FLUSH PRIVILEGES;
```

Reemplace el marcador por una contraseña fuerte que no se versione. Si se usa
MySQL 8 con `caching_sha2_password`, verifique la compatibilidad del conector
incluido (MySQL Connector/J 9.6.0) o ajuste el método de autenticación.

### 4. Configurar la conexión Java

La aplicación **no contiene credenciales reales en el código**. La configuración se resuelve en este orden:

1. Propiedades del sistema, por ejemplo `-Dsgecu.db.password=...`.
2. Variables de entorno: `SGECU_DB_URL`, `SGECU_DB_USER`, `SGECU_DB_PASSWORD`, `SGECU_DB_NAME`, `SGECU_RESPALDOS_DIR`.
3. Archivo `config/application.properties`.
4. Valores por defecto (solo para desarrollo local sin contraseña): `jdbc:mysql://localhost:3306/sgecu`, usuario `root`, contraseña vacía y directorio `C:\SGECU\Respaldos`. **Estos valores no son seguros para instalaciones reales**: sobrescríbalos siempre con la cuenta dedicada del paso 3.

Para configurar el entorno local:

```powershell
Copy-Item config\application.properties.example config\application.properties
```

Edite el archivo copiado con sus valores reales. Ese archivo está ignorado por Git.

Ejemplo de ejecución con propiedades:

```powershell
java -Dsgecu.db.user=mi_usuario -Dsgecu.db.password=mi_clave -jar dist\PROTOTIPO.jar
```

Si no hay conexión, el arranque muestra un error claro y termina con código `1`. Las operaciones posteriores muestran avisos en la interfaz y registran el detalle en consola.

## Compilación y ejecución

### Con Ant

```powershell
& 'C:\Program Files\netbeans\extide\ant\bin\ant.bat' -f build.xml compile
& 'C:\Program Files\netbeans\extide\ant\bin\ant.bat' -f build.xml jar
java -jar "dist\PROTOTIPO.jar"
```

Ant copia automáticamente los JAR de `lib/` a `dist/lib/` y genera el manifiesto
con `Main-Class: prototipo.Main` y `Class-Path` relativo a `lib/*.jar`. Por eso
**`dist/PROTOTIPO.jar` y `dist/lib/` deben permanecer juntos**; si se copia el
JAR a otra carpeta, se debe copiar también `dist/lib/` junto a él. No hay rutas
absolutas en el manifiesto: el JAR funciona independientemente de la ubicación
del proyecto siempre que `lib/` lo acompañe.

### Compilación manual equivalente (comprobación de fuentes)

```powershell
$jars = (Get-ChildItem lib\*.jar | ForEach-Object { $_.FullName }) -join ';'
$files = @(Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName })
New-Item -ItemType Directory -Force -Path build\classes-manual | Out-Null
javac --release 17 -encoding UTF-8 -cp $jars -d build\classes-manual $files
```

Este comando verifica que todas las fuentes compilan con Java 17. Para generar
un JAR ejecutable con recursos e iconos, use `ant jar`.

### Desde NetBeans

Abra el proyecto y use **Clean and Build**. Las rutas de dependencias en `nbproject/project.properties` son relativas a `lib/`, por lo que el proyecto puede clonarse en cualquier directorio.

## Arquitectura MVC

- **Modelo:** `SistemaModel` y records inmutables. No importan Swing.
- **Vista:** componentes Swing. No ejecutan SQL ni deciden reglas de negocio. `EventoDialog` recibe los catálogos desde el controlador.
- **Controlador:** registra listeners, valida, coordina DAO y actualiza la vista. Mantiene el estado de sesión/intentos de login.
- **DAO:** único lugar con SQL; usa `try-with-resources` y `PreparedStatement`.
- **Segundo plano:** `TareasSegundoPlano` centraliza `SwingWorker`; los resultados se publican siempre en el EDT.

## Seguridad

- Las credenciales de base de datos se eliminaron del código fuente.
- El comando de respaldo ya no expone la contraseña como argumento de proceso: usa un archivo `.cnf` temporal con `--defaults-extra-file`, borrado al finalizar.
- No se concatenan datos del usuario en SQL; los filtros dinámicos de reportes usan parámetros.
- **Riesgo pendiente:** las contraseñas y respuestas de seguridad se guardan/comparan en texto plano. Corregirlo requiere cambiar el esquema y migrar datos; se documenta pero no se modifica sin autorización.
- **No publique el respaldo original:** `SGECU_20260901_1857.sql` contiene datos personales, correos, respuestas de seguridad y contraseñas reales en texto plano. `database/schema.sql` y `database/seed.sql` se generaron sin copiar esa información; mantenga el respaldo y `config/application.properties` fuera de GitHub.

## Validación

Se ejecutaron correctamente:

- `javac --release 17` sobre todo `src/` (sin errores; aviso `unchecked` preexistente en `ProgramasView`).
- `ant compile` y `ant jar` con las nuevas rutas relativas.
- `database/schema.sql` y `database/seed.sql` sobre bases aisladas de prueba con MariaDB 12.3.3 (14 tablas, 1 vista, 12 FKs, catálogos y restricciones verificados; bases de prueba eliminadas después). Ver detalle en `database/README.md`.
- Comando de compilación manual corregido arriba (`javac --release 17 ... $files`) ejecutado sin errores.
- `java -jar dist\PROTOTIPO.jar` ejecutado desde una copia aislada (JAR + `dist/lib/` en otra carpeta) con una conexión de prueba inválida: `Main-Class`, `Class-Path`, Connector/J y Swing cargaron correctamente y el sistema llegó a la validación de BD, mostrando el error esperado. **No se ejecutó el flujo completo de login/CRUD/PDF/respaldos** porque requiere credenciales y administrador configurados por el propietario.

No hay pruebas unitarias ni de integración en el repositorio. Antes de publicar una versión se recomienda validar manualmente:

1. Login correcto, credenciales inválidas y bloqueo tras 3 intentos.
2. Navegación a todas las pantallas y carga de tablas.
3. Alta/edición/eliminación de eventos, programas y grupos.
4. Filtrado de reportes, generación de PDF e historial.
5. Creación, restauración y eliminación de respaldos.
6. Recordatorios automáticos y notificaciones.

## Notas para publicar en GitHub

- `.gitignore` excluye `build/`, `dist/` (excepto `script.iss`), `tmp/`, `reportes_pdf/`, `nbproject/private/`, `test/`, `config/application.properties`, `*.cnf` y **`SGECU_20260901_1857.sql`**. Antes de publicar, confirme con `git status` que el respaldo y cualquier configuración local no aparecen como archivos a versionar.
- Los JAR de `lib/` se versionan deliberadamente para que el proyecto compile sin descargas externas.
- No se incluye licencia: su adición queda pendiente de decisión del propietario.
- `dist/config.xml` y el instalador generado contienen rutas absolutas de la máquina original; son artefactos ignorados y no deben versionarse. `dist/script.iss` se conserva como referencia, pero también contiene rutas absolutas del equipo original: revíselas y ajústelas antes de compilar un instalador.
- Antes de publicar, revise `src/prototipo/view/manual_usuario.pdf` (recurso incluido en el JAR): contiene al menos un correo de contacto incrustado que el propietario debe validar o anonimizar si no desea difundirlo.
