# SGECU — Sistema de Gestión de Eventos de la Comunidad Universitaria

## Descripción

Aplicación de escritorio **Java Swing** para planificar, registrar y dar seguimiento a eventos cívicos, académicos e institucionales de la comunidad universitaria. Centraliza la agenda de actos internos y externos, la convocatoria por programas y grupos, las alertas y notificaciones, los reportes PDF y los respaldos de la base de datos, evitando el control manual disperso de fechas, participantes y avisos.

Está implementada con **Java 17**, **MariaDB 12.3.3** (validado) y una arquitectura **MVC** clásica con capa **DAO**, construida con **NetBeans + Ant**. Todas las consultas parametrizables usan `PreparedStatement` y las operaciones pesadas se ejecutan fuera del EDT.

## Capturas de pantalla

Capturas reales de la interfaz tomadas sobre `sgecu_demo` (base de demostración con datos **100 % ficticios**). Las rutas son relativas al repositorio.

### Inicio de sesión

![Inicio de sesión](docs/screenshots/login.png)

### Panel principal (Dashboard)

![Panel principal](docs/screenshots/dashboard.png)

### Gestión de eventos

![Gestión de eventos](docs/screenshots/eventos.png)

### Programas educativos y grupos

![Programas educativos](docs/screenshots/pro_educativos.png)

### Reportes

![Reportes](docs/screenshots/reportes.png)

### Notificaciones

![Notificaciones](docs/screenshots/notificaciones.png)

### Otros módulos disponibles

| Módulo | Captura |
|---|---|
| Calendario de eventos | ![Calendario de eventos](docs/screenshots/calendario.png) |
| Administración de usuarios | ![Administración de usuarios](docs/screenshots/usuarios.png) |
| Respaldo de base de datos | ![Respaldo de base de datos](docs/screenshots/respaldo.png) |
| Manual de usuario | ![Manual de usuario](docs/screenshots/manual_u.png) |

> `acerca_de.png` y `cerrar_sesion.png` permanecen en `docs/screenshots/`, pero no se incrustan en este README porque muestran los nombres reales del equipo en la pantalla «Acerca de» y un diálogo de cierre de sesión.

## Funcionalidades principales

Verificadas contra el código fuente del proyecto:

- **Gestión de eventos universitarios:** alta, edición y eliminación de eventos internos y externos; búsqueda y filtros por tipo; estados `PROGRAMADO`, `REALIZADO` y `CANCELADO` con motivo; convocatorias `GENERAL` o `POR_GRUPOS`; detalle de lugar, horario y programas participantes. Al guardar o editar, `EventoController` detecta fines de semana y días festivos del catálogo y registra la cancelación automática con el motivo correspondiente.
- **Administración de programas educativos y grupos:** alta, modificación, eliminación y búsqueda de programas y grupos académicos, con vinculación de grupos a eventos mediante `evento_grupo`.
- **Administración de usuarios y roles:** altas, ediciones y eliminación de cuentas; roles `ADMINISTRADOR` y `USUARIO` con menús restringidos por rol; cuentas activas/inactivas; bloqueo tras 3 intentos fallidos de acceso y recuperación de contraseña mediante pregunta y respuesta de seguridad.
- **Notificaciones y recordatorios:** historial filtrable por palabra clave y estado, detalle de mensaje, «Marcar Todo como Leído» y «Vaciar Historial». `RecordatorioScheduler` genera alertas automáticas para eventos próximos a 3, 1 y 0 días (ejecución cada 10 segundos, configuración de prueba).
- **Generación de reportes PDF:** vista previa filtrable por rango de fechas y tipo de evento, exportación a PDF con iTextPDF (`GeneradorPDF1`), registro en el historial de reportes y apertura de archivos generados.
- **Creación y restauración de respaldos de base de datos:** crear, restaurar y eliminar respaldos `.sql` y abrir la carpeta de almacenamiento, usando `mysqldump`/`mysql` mediante `ProcessBuilder`, en segundo plano y con la contraseña entregada por un archivo `.cnf` temporal eliminado al finalizar.
- **Apoyo a la operación diaria:** panel principal con totales, alertas y próximos eventos; calendario mensual con indicadores de eventos y días festivos; manual de usuario en PDF y pantalla «Acerca de».

## Tecnologías utilizadas

| Capa / herramienta | Detalle |
|---|---|
| Lenguaje | Java 17 (`--release 17`, class file version 61) |
| Interfaz | Java Swing (NetBeans GUI builder y código manual) |
| Arquitectura | MVC + DAO; records inmutables en el modelo |
| Base de datos | MariaDB 12.3.3 (único motor validado); InnoDB, `utf8mb4_unicode_ci` |
| Conectividad | MySQL Connector/J 9.6.0 |
| PDF | iTextPDF 5.5.13.3; LGoodDatePicker 11.2.1 |
| Build | NetBeans + Ant (`build.xml`, `nbproject/`) |
| Respaldos | `mysqldump` y `mysql` (requeridos solo para esa función) |
| Instalador | Inno Setup (`dist/script.iss`, referencia histórica) |

## Estado actual

| Aspecto | Valor |
|---|---|
| Compilación | Java 17, `ant compile` y `ant jar` correctos |
| Esquema | 14 tablas, 1 vista (`vista_eventos_completos`), 12 claves foráneas |
| Pruebas automáticas | No existen en el repositorio |
| Entorno de instalación | `sgecu` (destino habitual de la aplicación) |
| Entorno de demostración | `sgecu_demo` opcional, con datos ficticios y capturas ya tomadas |
| Validación funcional completa de UI | Pendiente (login, CRUD, PDF y respaldos de extremo a extremo) |

## Arquitectura MVC

- **Modelo:** `SistemaModel` y records inmutables (`model/`). Mantienen el estado en memoria y **no dependen de Swing**.
- **Vista:** formularios y componentes Swing (`view/`). No ejecutan SQL ni deciden reglas de negocio; `EventoDialog`, por ejemplo, recibe los catálogos y el usuario de sesión desde el controlador.
- **Controlador:** (`controller/`) registra listeners, valida entradas, coordina los DAO y actualiza la vista. `AppController` gestiona la sesión, los intentos de login, el rol y la navegación; `MainFrame` recibe `Usuario` y `esAdmin` por constructor.
- **DAO:** (`dao/`) único lugar con SQL; usa `try-with-resources` y `PreparedStatement`, sin concatenar datos del usuario en consultas.
- **Segundo plano y EDT:** `TareasSegundoPlano` centraliza `SwingWorker` para carga inicial, consultas, generación de PDF y respaldos; los resultados se publican siempre en el **Event Dispatch Thread (EDT)** mediante `SwingUtilities.invokeLater`. `Main` valida la conexión y construye `SistemaModel` en segundo plano y usa un `CountDownLatch` para impedir que la JVM termine antes de mostrar `LoginView`. `RecordatorioScheduler` ejecuta la verificación periódica en un `ScheduledExecutorService` y actualiza el modelo en el EDT.

## Estructura del proyecto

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
config/                    Plantilla application.properties.example (sin credenciales reales)
database/                  schema.sql, seed.sql y README.md de instalación de BD
database/demo/             create_demo.sql, seed_demo.sql y README.md de la base ficticia
docs/                      INFORME_TECNICO.md y screenshots/ (capturas del sistema)
dist/script.iss            Fuente del instalador Inno Setup (se conserva)
```

## Requisitos

- JDK 17 o superior (el JAR generado contiene clases con versión 61 = Java 17).
- **MariaDB 12.3.x** en ejecución, con la base `sgecu` instalada mediante `database/schema.sql` y `database/seed.sql`. Es el único motor/versión validado. **MySQL 8 no ha sido probado** y presenta una limitación conocida con `ONLY_FULL_GROUP_BY` en los reportes; consulte `database/README.md`.
- NetBeans (opcional) o Ant. NetBeans incluye Ant en `C:\Program Files\netbeans\extide\ant\bin\ant.bat`.
- `mysqldump` y `mysql` en el `PATH` solo si se van a usar las funciones de respaldo/restauración.

> El esquema completo (14 tablas y 1 vista) y los catálogos iniciales están en `database/`. Consulte **`database/README.md`** para la instalación detallada, comprobación y problemas conocidos.

## Instalación y configuración

**Instalación limpia (`sgecu`):** es el destino habitual de la aplicación y el que se obtiene al ejecutarla sin configuración adicional. **`sgecu_demo`** es un entorno opcional e independiente para pruebas visuales; no forma parte de la instalación original (véase la sección siguiente).

### 1. Crear esquema y catálogos

Desde la raíz del proyecto (con `mysql.exe` en el `PATH`):

```powershell
mysql -u root -p --default-character-set=utf8mb4 -e "SOURCE database/schema.sql"
mysql -u root -p --database=sgecu --default-character-set=utf8mb4 -e "SOURCE database/seed.sql"
```

`schema.sql` crea la base de datos `sgecu` (InnoDB, `utf8mb4_unicode_ci`), las 14 tablas, sus claves foráneas/índices y la vista `vista_eventos_completos`. `seed.sql` carga únicamente catálogos públicos (estados, tipos, motivos, días festivos y programas educativos). Ejecutar en ese orden y sobre una BD vacía.

### 2. Crear el administrador inicial (manual)

`seed.sql` **no incluye usuarios** para no publicar información personal ni contraseñas del respaldo. Antes de iniciar sesión, cree un administrador con una contraseña elegida por usted (`Rol='ADMINISTRADOR'`, `Estado=1`); el procedimiento está documentado en `database/README.md`.

### 3. Usar un usuario dedicado con permisos mínimos (obligatorio en instalaciones reales)

Los comandos de creación del esquema se muestran con `root -p` solo para la provisión inicial. **No configure la aplicación con `root` ni con contraseña vacía**: cree una cuenta exclusiva para SGECU con permisos limitados a esa base:

```sql
CREATE USER 'sgecu_app'@'localhost' IDENTIFIED BY '[CONTRASENA_UNICA_Y_SECRETA]';
GRANT SELECT, INSERT, UPDATE, DELETE ON `sgecu`.* TO 'sgecu_app'@'localhost';
-- Solo si va a usar respaldos/restauración desde la interfaz:
GRANT LOCK TABLES, SHOW VIEW, EVENT, TRIGGER ON `sgecu`.* TO 'sgecu_app'@'localhost';
FLUSH PRIVILEGES;
```

Reemplace el marcador por una contraseña fuerte que no se versione. Si se usa MySQL 8 con `caching_sha2_password`, verifique la compatibilidad del conector incluido (MySQL Connector/J 9.6.0) o ajuste el método de autenticación.

### 4. Configurar la conexión Java

La aplicación **no contiene credenciales reales en el código**. `ConfiguracionBD` resuelve cada valor en este orden:

1. Propiedades del sistema, por ejemplo `-Dsgecu.db.password=...`.
2. Variables de entorno: `SGECU_DB_URL`, `SGECU_DB_USER`, `SGECU_DB_PASSWORD`, `SGECU_DB_NAME`, `SGECU_RESPALDOS_DIR`.
3. Archivo local `config/application.properties`.
4. Valores por defecto (solo para desarrollo local sin contraseña): `jdbc:mysql://localhost:3306/sgecu`, usuario `root`, contraseña vacía y directorio `C:\SGECU\Respaldos`. **Estos valores no son seguros para instalaciones reales**: sobrescríbalos siempre con la cuenta dedicada del paso 3.

Para crear la configuración local a partir de la plantilla:

```powershell
Copy-Item config\application.properties.example config\application.properties
```

Edite el archivo copiado con sus valores reales; está ignorado por Git. Ejemplo de ejecución con propiedades:

```powershell
java -Dsgecu.db.user=mi_usuario -Dsgecu.db.password=mi_clave -jar dist\PROTOTIPO.jar
```

Si no hay conexión, el arranque muestra un error claro y termina con código `1`. Las operaciones posteriores muestran avisos en la interfaz y registran el detalle en consola.

## Base de datos de demostración

Existe una base de datos independiente llamada **`sgecu_demo`**, con información **completamente ficticia** (personas, eventos, grupos, notificaciones y correos `@example.com`). Sirve para recorrer visualmente todos los módulos y generar capturas de pantalla sin alterar `sgecu` ni usar datos del respaldo original; **no forma parte de los datos de instalación originales**.

Los scripts y el procedimiento completo de creación, carga y conexión están en **[`database/demo/README.md`](database/demo/README.md)**. No se incluyen credenciales de demostración en este README. Para alternar entre bases sin modificar el código Java, use `-Dsgecu.db.url=...` y `-Dsgecu.db.name=...`, las variables `SGECU_DB_*` o un `config/application.properties` local.

## Compilación y ejecución

### Con Ant

```powershell
& 'C:\Program Files\netbeans\extide\ant\bin\ant.bat' -f build.xml compile
& 'C:\Program Files\netbeans\extide\ant\bin\ant.bat' -f build.xml jar
java -jar "dist\PROTOTIPO.jar"
```

Sin parámetros ni archivo local, el JAR se conecta a la instalación limpia `sgecu`. Ant copia automáticamente los JAR de `lib/` a `dist/lib/` y genera el manifiesto con `Main-Class: prototipo.Main` y `Class-Path` relativo a `lib/*.jar`. Por eso **`dist/PROTOTIPO.jar` y `dist/lib/` deben permanecer juntos**; si se copia el JAR a otra carpeta, se debe copiar también `dist/lib/`. No hay rutas absolutas en el manifiesto: el JAR funciona independientemente de la ubicación del proyecto siempre que `lib/` lo acompañe.

### Compilación manual equivalente (comprobación de fuentes)

```powershell
$jars = (Get-ChildItem lib\*.jar | ForEach-Object { $_.FullName }) -join ';'
$files = @(Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName })
New-Item -ItemType Directory -Force -Path build\classes-manual | Out-Null
javac --release 17 -encoding UTF-8 -cp $jars -d build\classes-manual $files
```

Este comando verifica que todas las fuentes compilan con Java 17. Para generar un JAR ejecutable con recursos e iconos, use `ant jar`.

### Desde NetBeans

Abra el proyecto y use **Clean and Build**. Las rutas de dependencias en `nbproject/project.properties` son relativas a `lib/`, por lo que el proyecto puede clonarse en cualquier directorio.

## Seguridad y limitaciones

- Las credenciales de base de datos se eliminaron del código fuente.
- El comando de respaldo ya no expone la contraseña como argumento de proceso: usa un archivo `.cnf` temporal con `--defaults-extra-file`, borrado al finalizar.
- No se concatenan datos del usuario en SQL; los filtros dinámicos de reportes usan parámetros.
- **Riesgo pendiente:** las contraseñas y respuestas de seguridad se guardan y comparan en **texto plano** (`UsuarioDAO`). Corregirlo requiere cambiar el esquema y migrar datos; se documenta pero no se modifica sin autorización. El sistema **no está listo para producción**.
- **No publique el respaldo original:** `SGECU_20260901_1857.sql` contiene datos personales, correos, respuestas de seguridad y contraseñas reales en texto plano. `database/schema.sql` y `database/seed.sql` se generaron sin copiar esa información; mantenga el respaldo y `config/application.properties` fuera de GitHub.
- **No existen pruebas automatizadas** (unitarias ni de integración) en el repositorio.
- **MySQL 8 no está validado**; en particular, `ReporteDAO` puede fallar bajo `ONLY_FULL_GROUP_BY`.
- **La validación funcional completa de todos los módulos está pendiente** (flujo real de login/CRUD/PDF/respaldos de extremo a extremo); las capturas evidencian la interfaz sobre datos ficticios, no sustituyen esa validación.
- Las rutas de `Archivo_PDF` en el historial de `sgecu_demo` son ejemplos: esos archivos no existen en disco hasta generarlos desde **Reportes**, por lo que «Abrir PDF» sobre esas filas avisa que el archivo no se encontró.
- `RecordatorioScheduler` está configurado con una frecuencia de 10 segundos para pruebas, no con la periodicidad de producción.

### Consideraciones antes de publicar en GitHub

- `.gitignore` excluye `build/`, `dist/` (excepto `script.iss`), `tmp/`, `reportes_pdf/`, `nbproject/private/`, `test/`, `config/application.properties`, `*.cnf` y **`SGECU_20260901_1857.sql`**. Antes de publicar, confirme con `git status` que el respaldo y cualquier configuración local no aparecen como archivos a versionar.
- Los JAR de `lib/` se versionan deliberadamente para que el proyecto compile sin descargas externas.
- No se incluye licencia: su adición queda pendiente de decisión del propietario.
- `dist/config.xml` y el instalador generado contienen rutas absolutas de la máquina original; son artefactos ignorados y no deben versionarse. `dist/script.iss` se conserva como referencia, pero también contiene rutas absolutas del equipo original: revíselas y ajústelas antes de compilar un instalador.
- Antes de publicar, revise `src/prototipo/view/manual_usuario.pdf` (recurso incluido en el JAR): contiene al menos un correo de contacto incrustado que el propietario debe validar o anonimizar si no desea difundirlo.

## Validación

**Pruebas realizadas:**

- `javac --release 17` sobre todo `src/` sin errores (solo el aviso `unchecked` preexistente en `ProgramasView`); comando de compilación manual documentado arriba ejecutado correctamente.
- `ant compile` y `ant jar` con rutas relativas → `BUILD SUCCESSFUL`.
- `database/schema.sql` y `database/seed.sql` sobre bases aisladas de prueba con MariaDB 12.3.3: 14 tablas, 1 vista, 12 claves foráneas, catálogos y restricciones verificados; bases de prueba eliminadas después. Detalle en `database/README.md`.
- Verificación de integridad referencial y restricciones en base aislada: errores esperados `1452` (FK), `1062` (duplicado) y `1265` (ENUM), y consultas equivalentes a los DAO (`EventoDAO`, `ReporteDAO`, `NotificacionDAO`, `UsuarioDAO`, `DiaFestivoDAO`).
- `sgecu_demo`: inserciones, claves foráneas, vista `vista_eventos_completos`, consultas DAO, dominio `@example.com` y reejecución controlada verificados sobre MariaDB 12.3.3; la base `sgecu` permaneció sin cambios (checksums idénticos).
- Carga aislada de `dist/PROTOTIPO.jar` (JAR + `dist/lib/` en otra carpeta) con una conexión inválida: `Main-Class`, `Class-Path`, Connector/J y Swing cargaron correctamente y se mostró el error de conexión esperado; con la conexión válida, la ventana de acceso permanece visible.

**Pendiente de validación:**

1. Login correcto, credenciales inválidas y bloqueo tras 3 intentos.
2. Navegación a todas las pantallas y carga de tablas.
3. Alta/edición/eliminación de eventos, programas y grupos.
4. Filtrado de reportes, generación de PDF e historial.
5. Creación, restauración y eliminación de respaldos.
6. Recordatorios automáticos y notificaciones.

## Equipo y contribuciones

SGECU fue desarrollado como un proyecto colaborativo universitario, bajo mi liderazgo como responsable del proyecto.

### Liderazgo y desarrollo principal

- Lideré la planificación, organización y desarrollo del proyecto.
- Fui el principal responsable de la implementación de la aplicación y la integración de sus módulos.
- Coordiné el trabajo y seguimiento del equipo durante el desarrollo.

### Integrantes del equipo

Se reconoce la participación de los siguientes integrantes:

- **Oliver Edwin Juárez Nava** — Desarrollador Backend.
- **Nadia Abigail Limonteco Tecuapa** — Diseñador UI/UX.

Los nombres y créditos del equipo corresponden a los presentados en la sección «Acerca de» de la aplicación (definidos en `src/prototipo/view/AcercaDeView.java`), donde también se registra mi rol como **Desarrollador / Líder** del grupo **TIID**.
