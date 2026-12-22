# Informe técnico de auditoría y refactorización — SGECU

## 1. Estado inicial

- Proyecto Java Swing con arquitectura MVC reconocible pero con fugas de responsabilidad.
- Build NetBeans/Ant, origen Java 25 y dependencias referenciadas por rutas absolutas de varias máquinas.
- Credenciales de base de datos hardcodeadas en `Conexion` y `RespaldoController`.
- Sin pruebas automáticas.
- Artefactos generados (`build/`, `dist/`, `tmp/`) y configuración privada de NetBeans dentro del árbol del proyecto.
- Compilación base correcta con JDK 25 y JAR de `dist/lib`.

## 2. Fase 1 — Diagnóstico

Hallazgos críticos:

1. Credenciales reales en código y contraseña expuesta en línea de comandos durante respaldos.
2. Build no reproducible por 13 referencias absolutas a JAR.
3. Java 25 obligatorio, poco portable para entornos con JDK 17/21.
4. Operaciones de base de datos y procesos bloqueantes ejecutados en el EDT.
5. `EventoDialog` consultaba catálogos y creaba lugares directamente.
6. `LoginView` contaba intentos y llamaba a `System.exit`.
7. `MainFrame` leía la sesión global para decidir menús.
8. Contraseñas y respuestas de seguridad en texto plano.

Hallazgos positivos:

- Los DAO usaban `PreparedStatement`; no se encontró concatenación de datos del usuario en SQL.
- `SistemaModel` y los records no dependen de Swing.
- El patrón worker + `invokeLater` ya existía en `RecordatorioScheduler`.

## 3. Fase 2 — Refactorización

### Seguridad y configuración

- Nuevo `prototipo.database.ConfiguracionBD`: propiedades del sistema → variables de entorno → `config/application.properties` → defaults sin secretos.
- `Conexion` reescrito como fábrica que usa `ConfiguracionBD`.
- `RespaldoController` reescrito:
  - sin credenciales literales;
  - `ProcessBuilder` en lugar de `cmd.exe /c`;
  - contraseña entregada por archivo `.cnf` temporal (`--defaults-extra-file`), eliminado al finalizar;
  - ejecución en `SwingWorker` y botones deshabilitados durante la operación;
  - nombre de base de datos shown por `RespaldoView.setNombreBaseDatos`.
- Verificado: no queda la credencial literal original en el código fuente ni en la configuración del árbol del proyecto.

### Build reproducible

- JARs copiados a `lib/` y referencias absolutas reemplazadas por rutas relativas en `nbproject/project.properties`.
- `javac.source` y `javac.target` cambiados de 25 a 17. El código usa records, text blocks y `switch` arrows, compatibles con Java 17.

### MVC

- `EventoDialog` ya no instancia `CatalogoDAO`: recibe catálogos y usuario de sesión por constructor. La resolución/creación del lugar se movió a `EventoController.resolverLugar`.
- `LoginView` perdió el contador y `System.exit`; expone `mostrarIntentoFallido` y `onWindowClose`.
- `AppController` gestiona intentos, cierre de aplicación, usuario/rol y dashboard.
- `MainFrame` recibe `Usuario` y `esAdmin` por constructor, eliminando su dependencia de `SesionUsuario`.
- `ReporteController` usa el usuario real de sesión en lugar de `"Administrador"` / `1`.
- `ProgramaEducativoDAO` reescrito con `try-with-resources` y `executeUpdate() > 0`.

### EDT y segundo plano

- Nuevo helper `TareasSegundoPlano` basado en `SwingWorker`.
- Carga inicial y validación de conexión en `Main`.
- Dashboard, eventos, usuarios, notificaciones, programas/grupos, calendario, reportes y recuperación de contraseña movidos a segundo plano.
- `GeneradorPDF1` recibió una sobrecarga que trabaja con columnas/filas, sin leer componentes Swing desde el worker.
- `ReporteController` captura la vista previa en el EDT y publica resultados/historial en el EDT.

### Limpieza

- Eliminado código muerto: wrapper `limpiarPanelDetallesVisuales`, consultas DAO sin uso (`listarProximos`, `obtenerIdsGruposPorEvento`, `obtenerMotivosCancelacion`, `obtenerTiposReporte`, `buscarPorId`) y cálculo innecesario en `ProgramaController`.

## 4. Fase 3 — Validación

Comandos ejecutados:

| Validación | Resultado |
|---|---|
| `javac --release 17 -encoding UTF-8 -cp lib\*.jar -d <temp> @<fuentes>` | ✅ Sin errores. Solo aviso `unchecked` preexistente en `ProgramasView`. |
| `ant -f build.xml compile` | ✅ `BUILD SUCCESSFUL`. Aviso de NetBeans por usar `-source/-target` en vez de `--release`. |
| `ant -f build.xml jar` | ✅ `BUILD SUCCESSFUL`; JAR regenerado y librerías copiadas a `dist/lib`. |
| Búsqueda de la credencial literal original en el árbol | ✅ Sin coincidencias. |

No se ejecutaron pruebas automáticas porque no existen. No se simularon resultados de CRUD, PDF ni respaldos: requieren base de datos configurada y validación manual.

## 5. Fase 4 — Preparación para GitHub

- `.gitignore`: excluye salidas de build, artefactos, configuración local con credenciales y directorios privados; conserva `dist/script.iss`.
- `config/application.properties.example`: plantilla sin credenciales reales.
- `README.md`: requisitos, configuración, compilación, ejecución, arquitectura, seguridad y checklist manual.
- Este informe: `docs/INFORME_TECNICO.md`.
- No se agregó licencia; queda sujeto a decisión del propietario.

## 6. Evaluación profesional

El proyecto pasó de un prototipo funcional pero frágil a una base publicable: compila con Java 17 desde cualquier directorio, no expone secretos, respeta MVC y realiza el trabajo pesado fuera del EDT.

Pendientes recomendables antes de una release:

1. Provisión del esquema SQL dentro del repositorio o como artefacto documentado.
2. Migración a hashing de contraseñas (PBKDF2/bcrypt/Argon2) con estrategia de migración de datos.
3. Transacciones para operaciones multi-paso (evento + grupos + notificación).
4. Pruebas unitarias de DAO con base de datos embebida o contenedor de pruebas.
5. Logging estructurado en sustitución de `printStackTrace`/`System.err`.
6. Revisión de `dist/config.xml` y del instalador con rutas relativas antes de redistribuir.
