# Documentación Técnica — Avance 2: GymAdmin Multiplataforma (KMP + Compose Multiplatform)

## 1. Resumen general del avance

En el Avance 2 se evolucionó el proyecto `gym-admin-cli` desde una aplicación de consola con una primera maqueta visual en escritorio hacia una aplicación multiplataforma estructurada con **Kotlin Multiplatform (KMP)**, **Compose Multiplatform**, **Material Design 3** y un flujo unidireccional de datos basado en **ViewModel** y `StateFlow`.

Toda la lógica de dominio, validaciones, servicios, repositorio de auditoría, ViewModels y pantallas compartibles fueron trasladados a `shared/src/commonMain`, manteniendo en `desktopApp` únicamente el punto de entrada de escritorio y la interfaz CLI original como referencia funcional. La interfaz pasó de usar datos demostrativos estáticos a consumir datos reales desde `data/usuarios.csv`, `data/administradores.csv` y `data/logs.csv`, con operaciones CRUD completas (incluido UPDATE) y una estética **Dark + Gold** con iconografía exclusiva de Material Design.

---

## 2. Estado inicial y problemas detectados en la auditoría

Durante la auditoría previa al desarrollo se identificaron los siguientes problemas críticos en el repositorio:

1. **Acoplamiento de la interfaz en `desktopApp`:** Toda la interfaz Compose (`GymAdminApp`, pantallas, tema, navegación y componentes) estaba ubicada dentro de `desktopApp/src/main/kotlin/com/gymadmin/app/ui/` en lugar de `shared/src/commonMain`.
2. **Módulo `:shared` sin soporte Compose ni ViewModel:** `shared/build.gradle.kts` no tenía aplicados los plugins de Compose Multiplatform ni las dependencias de `lifecycle-viewmodel-compose`, `kotlinx-coroutines-core` o `material-icons-extended`.
3. **Conflicto de rutas relativas y datos duplicados:** Existía un archivo `desktopApp/data/administradores.csv` duplicado con credenciales distintas a `data/administradores.csv`, originado porque la tarea `:desktopApp:run` de Gradle utiliza `desktopApp/` como directorio de trabajo. Además, `desktopApp/src/main/kotlin/com/gymadmin/app/main.kt` solo cargaba administradores y omitía la carga de `data/usuarios.csv`.
4. **Pantallas conectadas a datos ficticios:** `DashboardScreen`, `ClientesScreen` y `SuscripcionesScreen` dependían de `DatosDemostrativos.kt` en vez de consultar los registros reales en `Gestor`.
5. **Login sin ViewModel ni medidas de seguridad:** `LoginScreen` invocaba directamente `Gestor.iniciarSesion(...)` desde Compose, no contaba intentos fallidos, no bloqueaba tras el tercer intento, no dejaba trazabilidad en `logs.csv` y no registraba el último inicio de sesión.
6. **Cobertura incompleta de secciones:** Solo existían 3 secciones post-login (`Dashboard`, `Clientes`, `Suscripciones`) frente a las 6 secciones requeridas (`Login`, `Dashboard`, `Clientes`, `Administradores`, `Logs Administrativos`, `Métricas Financieras`).
7. **Operaciones CRUD y auditoría incompletas:** `Gestor` carecía de operación `UPDATE`, no existía edición/eliminación desde la UI ni confirmación de borrado, ni repositorio de logs.
8. **Iconografía improvisada y tema claro:** La navegación usaba letras (`"D"`, `"C"`, `"S"`) en lugar de iconos Material y el esquema visual era azul claro en lugar de Dark + Gold.
9. **Diagrama UML desactualizado:** `docs/uml.mmd` representaba exclusivamente el diseño CLI del Avance 1.

---

## 3. Cambios arquitectónicos

El sistema se reorganizó bajo una arquitectura en capas dentro de `shared/src/commonMain`, separando estrictamente responsabilidades:

- **Plataforma (`plataforma`):** Funciones `expect`/`actual` para obtener fecha/hora del sistema, resolver rutas de datos y leer/escribir/anexar archivos UTF-8 sin usar APIs JVM en `commonMain`.
- **Modelos e Interfaces (`modelos`, `interfaces`):** Entidades del dominio (`Usuario`, `Cliente`, `Administrador`, `Suscripcion`, `Fecha`, `RegistroLog`, `MetricasSistema`) y contratos (`Imprimible`, `RepositorioLogs`, `ObservadorSistema`).
- **Core (`core`):** Singleton `Gestor`, validaciones centralizadas (`ValidadorDatos`) y formateo multiplataforma (`Formateador`).
- **Repositorios y Servicios (`repositories`, `services`):** `CsvLogRepository`, `AuthService`, `MetricsService` y `GymAdminFacade`.
- **Presentación (`viewmodel`):** ViewModels basados en `androidx.lifecycle.ViewModel` con `StateFlow` inmutables (`*UiState`).
- **Interfaz Compartida (`ui`):** Tema Dark + Gold, navegación lateral, componentes reutilizables y pantallas conectadas únicamente a sus respectivos ViewModels.
- **Módulo `desktopApp`:** Reducido al lanzador de ventana Desktop (`main.kt`) y la versión de consola heredada (`cli/MainCli.kt`, `cli/Menu.kt`).

---

## 4. Organización de módulos y paquetes

```text
gym-admin-cli/
├── data/
│   ├── administradores.csv
│   └── usuarios.csv
├── docs/
│   ├── img/UML.pdf
│   └── uml.mmd
├── shared/
│   └── src/
│       ├── commonMain/kotlin/com/gymadmin/app/
│       │   ├── core/            (Formateador.kt, Gestor.kt, ValidadorDatos.kt)
│       │   ├── interfaces/      (Imprimible.kt, ObservadorSistema.kt, RepositorioLogs.kt)
│       │   ├── modelos/         (Administrador.kt, Cliente.kt, Fecha.kt, MetricasSistema.kt, RegistroLog.kt, Suscripcion.kt, Usuario.kt)
│       │   ├── plataforma/      (Plataforma.kt)
│       │   ├── repositories/    (CsvLogRepository.kt)
│       │   ├── services/        (AuthService.kt, GymAdminFacade.kt, MetricsService.kt)
│       │   ├── ui/
│       │   │   ├── components/  (BannerMensaje.kt, DialogoConfirmarEliminacion.kt, DialogoFormularioCliente.kt, EncabezadoPantalla.kt, EtiquetaEstado.kt, TablaDatos.kt, TarjetaIndicador.kt)
│       │   │   ├── navigation/  (BarraNavegacion.kt, Seccion.kt)
│       │   │   ├── screens/     (AdministradoresScreen.kt, ClientesScreen.kt, DashboardScreen.kt, LoginScreen.kt, LogsScreen.kt, MetricasScreen.kt)
│       │   │   ├── theme/       (Color.kt, Tema.kt)
│       │   │   └── GymAdminApp.kt
│       │   └── viewmodel/       (AdministradoresViewModel.kt, AppViewModel.kt, ClientesViewModel.kt, DashboardViewModel.kt, LoginViewModel.kt, LogsViewModel.kt, MetricasViewModel.kt)
│       ├── commonTest/kotlin/com/gymadmin/app/
│       │   ├── modelos/FechaTest.kt
│       │   └── SharedCommonTest.kt
│       ├── jvmMain/kotlin/com/gymadmin/app/plataforma/
│       │   └── Plataforma.jvm.kt
│       └── jvmTest/kotlin/com/gymadmin/app/
│           └── SharedLogicDesktopTest.kt
├── desktopApp/
│   └── src/main/kotlin/com/gymadmin/app/
│       ├── cli/                 (MainCli.kt, Menu.kt)
│       └── main.kt
├── DOCUMENTACION_AVANCE2.md
└── README.md
```

---

## 5. Responsabilidad de las principales clases

- **`Gestor` (`core/Gestor.kt`):** Singleton central del dominio. Carga, valida y guarda `usuarios.csv` y `administradores.csv`, genera IDs incrementales, ejecuta búsqueda por nombre/ID, actualiza clientes (`actualizarCliente`), elimina registros (`quitarCliente`) y calcula métricas base.
- **`ValidadorDatos` (`core/ValidadorDatos.kt`):** Centraliza validaciones de nombre completo, catálogo de planes (`Mensual`, `Trimestral`, `Anual`), costos no negativos, coherencia cronológica de fechas y análisis de campos CSV con comillas.
- **`Formateador` (`core/Formateador.kt`):** Provee formato de hora/fecha (`dd/MM/yyyy`, `HH:mm:ss`), moneda con separador de miles y porcentajes en Kotlin común sin depender de `java.text` ni `String.format`.
- **`CsvLogRepository` (`repositories/CsvLogRepository.kt`):** Implementa `RepositorioLogs` persistiendo cada evento administrativo en `data/logs.csv` y recuperando la marca de tiempo del último inicio de sesión por usuario.
- **`AuthService` (`services/AuthService.kt`):** Controla la autenticación contra `Gestor`, contabiliza intentos fallidos y activa un bloqueo temporal exclusivo de la ejecución actual al alcanzar 3 fallos.
- **`MetricsService` (`services/MetricsService.kt`):** Fuente única de cálculo para el Dashboard y la pantalla de Métricas Financieras, evitando duplicación de fórmulas entre pantallas.
- **`GymAdminFacade` (`services/GymAdminFacade.kt`):** Fachada unificada consumida por todos los ViewModels y sujeto emisor del patrón Observer (`ObservadorSistema`).
- **ViewModels (`viewmodel/*ViewModel.kt`):** Mantienen el estado de cada pantalla mediante `StateFlow`, escuchan eventos de `GymAdminFacade` y exponen acciones explícitas para la interfaz.

---

## 6. Funcionalidades implementadas en cada pestaña

1. **Login de Aplicación (`LoginScreen`):** Validación contra `administradores.csv`, visibilidad opcional de contraseña, indicador de intentos restantes, bloqueo automático tras 3 intentos fallidos durante toda la ejecución actual y registro de accesos/fallos/bloqueos en `logs.csv`.
2. **Dashboard (`DashboardScreen`):** Reloj y fecha del sistema actualizados cada segundo en `commonMain`, 5 tarjetas con datos reales (`Total usuarios registrados`, `Usuarios activos`, `Usuarios inactivos`, `Suscripciones activas`, `Suscripciones inactivas`) y tabla de distribución real por tipo de plan.
3. **Clientes (`ClientesScreen`):** Listado completo conectado a `usuarios.csv` con columnas `ID`, `Nombre completo`, `Suscripción`, `Fecha inicio`, `Fecha fin`, `Estado` y acciones por fila (`Editar` / `Eliminar`), búsqueda por `Nombre o ID`, `Solo nombre` o `Solo ID`, filtros de vigencia (`Todos`, `Vigentes`, `Vencidas`), alta de nuevos socios, actualización (`UPDATE`) mediante diálogo validado y eliminación (`DELETE`) con diálogo de confirmación.
4. **Administradores (`AdministradoresScreen`):** Resumen de administradores registrados/activos y tabla con `ID`, `Nombre de usuario` (con nombre completo como subtítulo), `Último inicio de sesión` y `Estado` (`Activo` / `Inactivo` e indicador de sesión activa), sin exponer contraseñas.
5. **Logs Administrativos (`LogsScreen`):** Visualización cronológica inversa (eventos más recientes primero) desde `logs.csv` con filtros por categoría (`Todos`, `Accesos`, `Clientes`, `Seguridad`) y barra de búsqueda textual.
6. **Métricas Financieras (`MetricasScreen`):** Presentación de los 6 indicadores requeridos (`Total de clientes registrados`, `Clientes al día`, `Clientes morosos`, `Tasa de morosidad`, `Recaudación total acumulada`, `Ticket promedio por socio`), desglose financiero por tipo de plan y nota metodológica transparente sobre la fuente real de datos.

---

## 7. Login y gestión de administradores

- **Autenticación exclusiva:** Solo usuarios registrados y activos en `data/administradores.csv` pueden ingresar al panel principal.
- **Bloqueo en memoria por ejecución:** `AuthService` mantiene `intentosFallidos` y `bloqueadoEnEjecucion`. Al tercer intento inválido consecutivo se bloquean nuevos intentos por el resto de la ejecución, deshabilitando el formulario en `LoginScreen`.
- **Persistencia del bloqueo entre recomposiciones o salidas:** `LoginViewModel` sincroniza su estado inicial directamente desde `GymAdminFacade.instanciaPorDefecto`, por lo que destruir o recrear la vista no reinicia el contador ni el bloqueo.
- **Reinicio limpio al cerrar la app:** Al no persistir ningún indicador de bloqueo en `administradores.csv` ni usar temporizadores, la única forma de restablecer el acceso es cerrar y volver a ejecutar la aplicación.
- **Protección de credenciales:** La tabla de administradores proyecta `AdminFilaUi` sin incluir el atributo `clave`, y `CsvLogRepository` jamás registra contraseñas.

---

## 8. Operaciones CRUD

Todas las operaciones sobre clientes se ejecutan a través de `GymAdminFacade`, validan datos con `ValidadorDatos`, persisten en `usuarios.csv`, registran auditoría en `logs.csv` y notifican a los observadores:

- **CREATE (`crearCliente`):** Genera automáticamente el siguiente ID único (`Gestor.generarSiguienteClienteId()`), valida nombre, plan, costo y rango de fechas, agrega el `Cliente` y guarda `usuarios.csv`.
- **READ (`obtenerClientes`, `buscarClientesPorNombre`, `buscarClientesPorId`, `buscarClientesGeneral`):** Consulta en memoria sincronizada con `usuarios.csv`, soportando filtros por nombre, ID y vigencia de suscripción.
- **UPDATE (`actualizarCliente`):** Localiza al cliente por ID, valida los cambios, reemplaza la instancia preservando su identificador y posición, persiste en `usuarios.csv` y revierte en memoria si ocurre algún fallo de escritura en disco.
- **DELETE (`eliminarCliente`):** Requiere confirmación explícita en `DialogoConfirmarEliminacion`, elimina al cliente vía `Gestor.quitarCliente`, actualiza `usuarios.csv` y registra el evento en `logs.csv`.

---

## 9. Persistencia CSV multiplataforma

- **Compatibilidad de formatos:**
  - `data/usuarios.csv`: conserva el encabezado `Id,Nombre Completo,Suscripcion,Costo,FechaInicio,FechaFin` y sus registros existentes.
  - `data/administradores.csv`: conserva el encabezado `Id,Nombre Completo,Usuario,Clave`.
  - `data/logs.csv`: utiliza el encabezado `Fecha,Hora,Accion,Actor,Detalle`, creándolo automáticamente al registrar el primer evento.
- **Resolución unificada de rutas:** `Plataforma.jvm.kt` implementa `resolverRutaDatos(nombreArchivo)` detectando automáticamente `data/` en la raíz del proyecto o `../data` cuando la app se lanza desde `:desktopApp:run` (también soporta la propiedad `gymadmin.data.dir`). Con esto se eliminó el duplicado erróneo `desktopApp/data/administradores.csv`.
- **Codificación y tolerancia a fallos:** Lectura y escritura explícitas en `UTF-8`, soporte para comillas dobles en nombres compuestos, omisión segura de líneas corruptas y captura de errores en `Gestor.ultimoErrorPersistencia`.

---

## 10. ViewModel, UiState y flujo unidireccional

- Se incorporaron 7 ViewModels en `shared/src/commonMain/kotlin/com/gymadmin/app/viewmodel/`: `AppViewModel`, `LoginViewModel`, `DashboardViewModel`, `ClientesViewModel`, `AdministradoresViewModel`, `LogsViewModel` y `MetricasViewModel`.
- Cada ViewModel expone un único `StateFlow<*UiState>` con clases `data class` inmutables, recolectadas en Compose mediante `collectAsStateWithLifecycle()`.
- Las pantallas emiten eventos de intención hacia el ViewModel (por ejemplo `actualizarBusqueda`, `guardarFormulario`, `intentarLogin`), sin contener lógica de negocio ni acceso directo a archivos CSV.
- En `GymAdminApp.kt` se garantiza un `LocalViewModelStoreOwner` válido en Compose Desktop para que la creación y limpieza (`onCleared()`) de los ViewModels funcione correctamente.

---

## 11. Patrones de diseño

| Patrón | Estado respecto al Avance 1 | Ubicación en el código | Problema que resuelve |
|---|---|---|---|
| **Singleton** | Conservado y evolucionado | `core/Gestor.kt` (`object Gestor`) y `GymAdminFacade.instanciaPorDefecto` | Mantiene una única fuente de verdad en memoria para clientes, administradores y estado de bloqueo durante la ejecución. |
| **Facade** | Incorporado | `services/GymAdminFacade.kt` | Simplifica la interacción de los ViewModels ocultando la coordinación entre `Gestor`, `AuthService`, `MetricsService`, `ValidadorDatos` y `CsvLogRepository`. |
| **Observer** | Incorporado | `interfaces/ObservadorSistema.kt`, `GymAdminFacade` (sujeto) y los 7 `ViewModel` (observadores) | Propaga cambios (`CLIENTES_ACTUALIZADOS`, `LOGS_ACTUALIZADOS`, `SESION_ACTUALIZADA`, etc.) en tiempo real hacia todas las pantallas activas sin acoplamiento directo. |

---

## 12. Diseño visual e iconografía

- **Tema Dark + Gold:** Centralizado en `ui/theme/Color.kt` y `ui/theme/Tema.kt` usando `darkColorScheme` de Material 3 con fondos negro/carbón (`#0C0D10`, `#14161C`), tarjetas elevadas (`#1C1F27`), bordes sutiles (`#2F3442`) y acento dorado (`#D4AF37`, `#E8C864`), acompañados de colores semánticos de alto contraste para estados vigentes, alertas y morosidad.
- **Iconografía Material Design:** Se integró `org.jetbrains.compose.material:material-icons-extended:1.7.3` en `:shared`. Todos los ítems de navegación, botones, campos de entrada, etiquetas de estado, diálogos y tablas utilizan `Icons.Rounded.*` o `Icons.AutoMirrored.Rounded.*`. No se utilizan emojis en ninguna parte de la interfaz ni de los mensajes visibles.

---

## 13. Dashboard y métricas financieras

Tanto `DashboardScreen` como `MetricasScreen` consumen el mismo servicio `MetricsService`, evitando cálculos duplicados:

- **Total de clientes registrados:** `clientes.size` desde `data/usuarios.csv`.
- **Clientes al día (`suscripcionesActivas`):** cantidad de clientes con `!cliente.esMoroso()` (fecha actual del sistema `<= fechaFin`).
- **Clientes morosos (`suscripcionesInactivas`):** cantidad de clientes con `cliente.esMoroso()` (fecha actual del sistema `> fechaFin`).
- **Tasa de morosidad:** `(clientesMorosos / totalClientes) * 100.0` (muestra `"No disponible"` si `totalClientes == 0`).
- **Recaudación total acumulada:** `Gestor.calcularGanancias()`, calculada como la suma del campo `Costo` de las suscripciones registradas en `data/usuarios.csv`.
- **Ticket promedio por socio:** `recaudacionAcumulada / totalClientes` (muestra `"No disponible"` si `totalClientes == 0`).

**Limitación documentada:** El proyecto no cuenta con un archivo independiente de pagos (`pagos.csv`) que registre abonos parciales o historial de cobros separados de la suscripción. Para no inventar datos financieros, la aplicación utiliza el valor nominal de las suscripciones en `data/usuarios.csv` e informa explícitamente este criterio en la propia pantalla `MetricasScreen`.

---

## 14. Logs administrativos

El archivo `data/logs.csv` almacena eventos con formato `Fecha,Hora,Accion,Actor,Detalle`:

- `LOGIN_EXITOSO`: acceso válido de un administrador (también alimenta la columna `Último inicio de sesión`).
- `LOGIN_FALLIDO`: intento fallido indicando el contador sobre el máximo de 3.
- `LOGIN_BLOQUEADO`: activación del bloqueo de seguridad por 3 intentos fallidos.
- `CIERRE_SESION`: salida voluntaria de la sesión administrativa.
- `REGISTRAR_CLIENTE`: creación de un nuevo cliente con su ID, nombre, plan y vigencia.
- `MODIFICAR_CLIENTE`: actualización (`UPDATE`) de un cliente existente.
- `ELIMINAR_CLIENTE`: baja (`DELETE`) confirmada de un cliente.

---

## 15. Dependencias modificadas o incorporadas

En `gradle/libs.versions.toml`, `shared/build.gradle.kts` y `desktopApp/build.gradle.kts`:

- `org.jetbrains.compose.material:material-icons-extended:1.7.3` (incorporada para iconografía Material multiplataforma en `:shared`).
- `org.jetbrains.kotlinx:kotlinx-coroutines-core:1.11.0` (incorporada en `:shared` para `StateFlow` y reloj del Dashboard).
- `org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0` (incorporada en `commonTest` de `:shared`).
- `compose.runtime`, `compose.foundation`, `compose.material3`, `compose.ui`, `androidx-lifecycle-viewmodelCompose` (`2.11.0`) y `androidx-lifecycle-runtimeCompose` (`2.11.0`) activadas directamente en `shared/commonMain`.
- En `desktopApp/build.gradle.kts` se removió la dependencia redundante `compose.material3`, ya que la UI pasó a `:shared`.

---

## 16. Pruebas y verificaciones realizadas

1. **Pruebas unitarias y de integración (`.\gradlew.bat :shared:jvmTest :desktopApp:compileKotlin check --no-daemon`):**
   - `FechaTest` (5 pruebas): suma de meses, años bisiestos, fechas inválidas, comparación cronológica y parseo CSV.
   - `SharedCommonTest` (7 pruebas): validaciones de nombres/costos/planes/rangos de fecha, parseo CSV con comillas, formateo monetario/porcentual/horario, cálculo de vencimiento sin mutación, actualización de `Cliente` y serialización segura de `RegistroLog`.
   - `SharedLogicDesktopTest` (5 pruebas en directorios temporales aislados sin alterar `data/` real): login exitoso y registro de último acceso sin contraseñas en `logs.csv`; bloqueo tras 3 intentos fallidos persistente durante la ejecución y reiniciable al crear nueva instancia; CRUD completo (`CREATE`, búsqueda por nombre/ID, `UPDATE`, `DELETE`) con recarga CSV; notificaciones del patrón Observer; consistencia entre Dashboard y Métricas; y lectura verificada de los 4 administradores y 99 clientes reales en `data/`.
   - **Resultado:** 17/17 pruebas aprobadas (`BUILD SUCCESSFUL`).
2. **Verificación de arranque gráfico Desktop (`.\gradlew.bat :desktopApp:run --no-daemon`):**
   - Se ejecutó la aplicación de escritorio comprobando que la ventana JVM permanece activa (`ALIVE_AFTER_25S=True`) sin errores en `stderr` ni creación de archivos duplicados en `desktopApp/data/`.
3. **Verificación estática KMP y restricciones:**
   - Se comprobó ausencia total de `import java.*`, `String.format` o APIs exclusivas de JVM en `shared/src/commonMain`.
   - Se comprobó ausencia total de emojis en la interfaz compartida, código nuevo y documentación.
   - Se verificó mediante `git diff data/` que `data/usuarios.csv` y `data/administradores.csv` no sufrieron modificaciones.

---

## 17. Limitaciones y aspectos pendientes

- **Ausencia de archivo separado de pagos:** Al no existir `pagos.csv`, las métricas de recaudación acumulada y ticket promedio representan montos nominales de suscripciones y no flujos de caja parciales ni reembolsos.
- **Target único compilado en la plantilla actual:** El módulo `:shared` declara actualmente `jvm()` como target activo, aunque toda la lógica, ViewModels y UI en `commonMain` están libres de dependencias JVM y preparados para agregar targets adicionales (como Android o iOS) en futuras iteraciones.
- **Versión CLI heredada (`desktopApp/src/main/kotlin/com/gymadmin/app/cli/`):** Conservada compilando correctamente contra `Gestor`, manteniendo el flujo original de consola separado del nuevo flujo gráfico KMP.

---

## 18. Resumen de commits relevantes

- `291d579` — `build(kmp): configure Compose Multiplatform, Lifecycle ViewModel and Material Icons in shared module`
- `a3d2ca2` — `feat(shared): implement KMP persistence, log repository, auth lockout, metrics service and facade`
- `9cef036` — `feat(viewmodel): add KMP ViewModels and immutable UiState with unidirectional data flow`
- `88cc59c` — `feat(ui): migrate shared Compose Multiplatform Dark+Gold UI with 6 sections and Material Icons`
- `631f68e` — `test(shared): add isolated unit/integration tests and ensure Desktop ViewModelStoreOwner`
