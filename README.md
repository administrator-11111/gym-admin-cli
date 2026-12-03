# Sistema de Administración de Gimnasio (`GymAdmin`)

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.12.2-4285F4.svg?logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![JVM](https://img.shields.io/badge/Platform-JVM%2017%2B-ED8B00.svg?logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Status](https://img.shields.io/badge/Status-En%20Desarrollo%20(GUI%20KMP)-brightgreen.svg)]()

> Aplicación de escritorio con interfaz gráfica desarrollada en **Kotlin Multiplatform (KMP)** y **Compose Multiplatform (Material 3)** para la gestión integral de socios, control de vencimiento de suscripciones, detección de morosos, auditoría de eventos y análisis financiero de ingresos en un gimnasio. Conserva además la interfaz de consola (CLI) original como referencia funcional.

---

## 📋 Tabla de Contenidos

1. [Problema y Solución](#-problema-y-solución)
2. [Arquitectura y Patrones de Diseño](#-arquitectura-y-patrones-de-diseño)
3. [Modelo de Dominio y Diagrama UML](#-modelo-de-dominio-y-diagrama-uml)
4. [Estructura del Proyecto](#-estructura-del-proyecto)
5. [Persistencia de Datos (CSV)](#-persistencia-de-datos-csv)
6. [Interfaz Gráfica de Usuario y Modo CLI](#-interfaz-gráfica-de-usuario-y-modo-cli)
7. [Instrucciones de Instalación y Ejecución](#-instrucciones-de-instalación-y-ejecución)
8. [Principios de POO Aplicados](#-principios-de-poo-aplicados)
9. [Tecnologías y Requisitos](#-tecnologías-y-requisitos)

---

## 🎯 Problema y Solución

### El Problema
Tradicionalmente, la administración de socios y planes en gimnasios medianos o locales se gestiona mediante planillas manuales o libretas físicas. Esto conlleva:
- Imposibilidad de detectar a tiempo a socios con planes vencidos (morosos).
- Errores humanos en el cálculo acumulado de ganancias y cuotas pagadas.
- Lentitud en los procesos de inscripción, edición, baja de clientes y auditoría.
- Falta de control de acceso administrativo y trazabilidad sobre las acciones realizadas.

### Nuestra Solución
**`GymAdmin`** evoluciona el proyecto original `gym-admin-cli` hacia una aplicación gráfica de escritorio basada en **Kotlin Multiplatform** que:
1. **Carga masiva y persistencia real en CSV:** Lee y sincroniza registros reales de clientes ([data/usuarios.csv](data/usuarios.csv)), administradores ([data/administradores.csv](data/administradores.csv)) y auditoría ([data/logs.csv](data/logs.csv)).
2. **Evaluación de morosidad en tiempo real:** Compara automáticamente las fechas de finalización de los planes contra la fecha actual del sistema obtenida mediante abstracción multiplataforma (`fechaActualDelSistema()`).
3. **CRUD completo con validación y confirmación:** Permite crear, buscar, editar (`UPDATE`) y eliminar (`DELETE`) socios desde diálogos validados sin riesgo de corrupción de datos.
4. **Seguridad y auditoría:** Protege el panel mediante inicio de sesión exclusivo para administradores activos, bloqueo en memoria tras 3 intentos fallidos durante la ejecución y registro cronológico de eventos sin exponer contraseñas.
5. **Panel financiero y operativo unificado:** Centraliza indicadores del gimnasio, reloj en vivo y desglose por tipo de plan (`Mensual`, `Trimestral`, `Anual`).

---

## 🏛 Arquitectura y Patrones de Diseño

El sistema se organiza en un proyecto Gradle multi-módulo compuesto por `:shared` (lógica multiplataforma, ViewModels y UI compartida en `commonMain`, más implementaciones JVM en `jvmMain`) y `:desktopApp` (lanzador de ventana Desktop y CLI heredada), bajo paquetes `com.gymadmin.app.*`:

- `plataforma`: Abstracciones `expect`/`actual` para fecha/hora del sistema, resolución de rutas y lectura/escritura UTF-8.
- `modelos` e `interfaces`: Entidades del dominio, DTOs de métricas (`ResumenDashboard`, `ResumenFinanciero`), registros de auditoría y contratos (`Imprimible`, `RepositorioLogs`, `ObservadorSistema`).
- `core`: Singleton `Gestor`, validaciones centralizadas (`ValidadorDatos`) y formateo multiplataforma (`Formateador`).
- `repositories` y `services`: Persistencia de logs (`CsvLogRepository`), autenticación (`AuthService`), cálculo unificado de indicadores (`MetricsService`) y fachada (`GymAdminFacade`).
- `viewmodel` y `ui`: 7 ViewModels con `StateFlow<*UiState>` inmutables y pantallas Compose Material 3 con flujo unidireccional de datos (UDF).

```text
┌──────────────────────────────────────────────────────────────────────┐
│                   desktopApp (main.kt / cli/MainCli.kt)              │
└───────────────────────────────┬──────────────────────────────────────┘
                                │ inicia UI
                                ▼
┌──────────────────────────────────────────────────────────────────────┐
│             ui (GymAdminApp + 6 Pantallas Material 3)                │
│      Observa StateFlow y envía intenciones de usuario                │
└───────────────────────────────┬──────────────────────────────────────┘
                                │
                                ▼
┌──────────────────────────────────────────────────────────────────────┐
│       viewmodel (App, Login, Dashboard, Clientes, Admins,            │
│                  Logs, Metricas) <<ObservadorSistema>>               │
└───────────────────────────────┬──────────────────────────────────────┘
                                │ consume y escucha eventos
                                ▼
┌──────────────────────────────────────────────────────────────────────┐
│                  GymAdminFacade <<Facade + Subject>>                 │
├──────────────────┬───────────────────────┬───────────────────────────┤
│   AuthService    │    MetricsService     │    CsvLogRepository       │
└────────┬─────────┴──────────┬────────────┴─────────────┬─────────────┘
         │                    │                          │
         ▼                    ▼                          ▼
┌─────────────────────────────────────────┐   ┌────────────────────────┐
│     Gestor <<Singleton>> + Modelos      │   │    data/logs.csv       │
└────────────────────┬────────────────────┘   └────────────────────────┘
                     │
                     ▼
┌──────────────────────────────────────────────────────────────────────┐
│        Plataforma KMP (expect/actual) ──► data/*.csv (UTF-8)         │
└──────────────────────────────────────────────────────────────────────┘
```

### Patrones de Diseño Aplicados
- **Singleton (`object Gestor` y `GymAdminFacade.instanciaPorDefecto`):** Garantiza una única fuente de verdad en memoria para clientes, administradores, contadores de IDs y estado de bloqueo por ejecución.
- **Facade (`GymAdminFacade`):** Desacopla los ViewModels de la coordinación interna entre `Gestor`, `AuthService`, `MetricsService`, `ValidadorDatos` y `CsvLogRepository`.
- **Observer (`ObservadorSistema` y `EventoSistema`):** Propaga notificaciones (`DATOS_CARGADOS`, `CLIENTES_ACTUALIZADOS`, `ADMINISTRADORES_ACTUALIZADOS`, `LOGS_ACTUALIZADOS`, `SESION_ACTUALIZADA`) hacia todos los ViewModels suscritos.
- **MVVM + Flujo Unidireccional de Datos (UDF):** Cada pantalla observa un único `StateFlow` inmutable y delega todas las acciones al ViewModel correspondiente.

---

## 📊 Modelo de Dominio y Diagrama UML

El diseño completo actualizado se encuentra en [docs/uml.mmd](docs/uml.mmd).

### Diagrama de Clases Simplificado (Mermaid)

```mermaid
classDiagram
    class Imprimible {
        <<interface>>
        +resumenDatos() String
    }

    class RepositorioLogs {
        <<interface>>
        +cargarLogs(rutaArchivo: String?) List~RegistroLog~
        +registrar(registro: RegistroLog) Result~Unit~
        +obtenerLogs() List~RegistroLog~
        +obtenerUltimoLoginPorUsuario() Map~String, String~
    }

    class ObservadorSistema {
        <<interface>>
        +onDatosActualizados(evento: EventoSistema) Unit
    }

    class Usuario {
        <<abstract>>
        +id: Int
        +nombreCompleto: String
        +resumenDatos() String
    }

    class Administrador {
        -nombreUsuario: String
        -clave: String
        -activo: Boolean
        -ultimoInicioSesion: String?
        +obtenerNombreUsuario() String
        +estaActivo() Boolean
        +obtenerUltimoInicioSesion() String?
        +registrarInicioSesion(fechaHora: String) Unit
        +validarCredenciales(usuario: String, clave: String) Boolean
        +resumenDatos() String
        +toCsvRow() String
    }

    class Cliente {
        -suscripcionActual: Suscripcion
        -activo: Boolean
        +estaActivo() Boolean
        +esMoroso() Boolean
        +conDatosActualizados(nuevoNombre: String, nuevaSuscripcion: Suscripcion) Cliente
        +obtenerCostoSuscripcion() Double
        +obtenerTipoPlan() String
        +obtenerFechaInicio() Fecha
        +obtenerFechaFin() Fecha
        +resumenDatos() String
        +toCsvRow() String
    }

    class Suscripcion {
        -tipoPlan: String
        -costo: Double
        -fechaInicio: Fecha
        -fechaFin: Fecha
        +obtenerTipoPlan() String
        +obtenerCosto() Double
        +obtenerFechaInicio() Fecha
        +obtenerFechaFin() Fecha
        +normalizarTipoPlan(tipoPlan: String)$ String
        +duracionMeses(tipoPlan: String)$ Int
        +calcularFechaFinDesde(fechaInicio: Fecha, tipoPlan: String)$ Fecha
    }

    class Fecha {
        -dia: Int
        -mes: Int
        -anio: Int
        +copiar() Fecha
        +sumarMeses(n: Int) Unit
        +compareTo(other: Fecha) Int
        +toString() String
        +desdeString(cadena: String)$ Fecha
    }

    class RegistroLog {
        +fecha: String
        +hora: String
        +accion: TipoAccionLog
        +actor: String
        +detalle: String
        +resumenDatos() String
        +toCsvRow() String
    }

    class Gestor {
        <<singleton>>
        -clientes: MutableList~Cliente~
        -administradores: MutableList~Administrador~
        +ultimoErrorPersistencia: String?
        +cargarAdministradores(rutaArchivo: String) Unit
        +guardarAdministradores(rutaArchivo: String) Boolean
        +cargarDatos(rutaArchivo: String) Unit
        +guardarDatos(rutaArchivo: String) Boolean
        +inscribirCliente(cliente: Cliente) Boolean
        +actualizarCliente(clienteActualizado: Cliente) Boolean
        +quitarCliente(id: Int) Boolean
        +buscarCliente(criterio: String) List~Cliente~
        +obtenerMorosos() List~Cliente~
        +iniciarSesion(usuario: String, clave: String) Administrador?
        +obtenerMetricas() Map~String, Any~
    }

    class GymAdminFacade {
        <<facade>>
        -repositorioLogs: RepositorioLogs
        -authService: AuthService
        -metricsService: MetricsService
        +inicializar(...) Result~Unit~
        +iniciarSesion(usuario: String, clave: String) ResultadoLogin
        +cerrarSesion() Unit
        +crearCliente(...) Result~Cliente~
        +actualizarCliente(...) Result~Cliente~
        +eliminarCliente(id: Int) Result~Cliente~
        +obtenerResumenDashboard() ResumenDashboard
        +obtenerResumenFinanciero() ResumenFinanciero
    }

%% Relaciones
    Imprimible <|.. Usuario : implementa
    Imprimible <|.. RegistroLog : implementa
    Usuario <|-- Administrador : hereda
    Usuario <|-- Cliente : hereda
    Cliente --> Suscripcion : tiene
    Suscripcion *-- Fecha : compone
    Gestor o-- Cliente : agrega
    Gestor o-- Administrador : agrega
    RepositorioLogs <|.. CsvLogRepository : implementa
    CsvLogRepository o-- RegistroLog : almacena
    GymAdminFacade --> RepositorioLogs : delega auditoría
    GymAdminFacade --> AuthService : delega acceso
    GymAdminFacade --> MetricsService : delega métricas
    GymAdminFacade ..> Gestor : coordina CRUD
    GymAdminFacade o-- ObservadorSistema : notifica
```

---

## 📁 Estructura del Proyecto

```text
gym-admin-cli/
├── data/
│   ├── administradores.csv                 # Cuentas administrativas autorizadas
│   ├── logs.csv                            # Historial de auditoría de eventos
│   └── usuarios.csv                        # Dataset de clientes y suscripciones
├── desktopApp/
│   ├── build.gradle.kts                    # Configuración Compose Desktop
│   └── src/main/kotlin/com/gymadmin/app/
│       ├── cli/
│       │   ├── MainCli.kt                  # Punto de entrada CLI heredado
│       │   └── Menu.kt                     # Interfaz interactiva de consola (REPL)
│       └── main.kt                         # Punto de entrada gráfico Desktop
├── docs/
│   ├── img/
│   │   └── UML.pdf                         # Diagrama UML renderizado
│   └── uml.mmd                             # Diagrama completo multiplataforma en Mermaid
├── gradle/
│   ├── libs.versions.toml                  # Catálogo centralizado de versiones
│   └── wrapper/                            # Gradle Wrapper (9.5.1)
├── shared/
│   ├── build.gradle.kts                    # Configuración módulo KMP (:shared)
│   └── src/
│       ├── commonMain/
│       │   ├── composeResources/drawable/
│       │   │   └── login_bg.jpeg           # Fondo de pantalla de inicio de sesión
│       │   └── kotlin/com/gymadmin/app/
│       │       ├── core/                   # Formateador.kt, Gestor.kt, ValidadorDatos.kt
│       │       ├── interfaces/             # Imprimible.kt, ObservadorSistema.kt, RepositorioLogs.kt
│       │       ├── modelos/                # Administrador.kt, Cliente.kt, Fecha.kt, MetricasSistema.kt, RegistroLog.kt, Suscripcion.kt, Usuario.kt
│       │       ├── plataforma/             # Plataforma.kt (expect)
│       │       ├── repositories/           # CsvLogRepository.kt
│       │       ├── services/               # AuthService.kt, GymAdminFacade.kt, MetricsService.kt
│       │       ├── ui/
│       │       │   ├── components/         # BannerMensaje, Diálogos, Encabezado, EtiquetaEstado, TablaDatos, TarjetaIndicador
│       │       │   ├── navigation/         # BarraNavegacion.kt, Seccion.kt
│       │       │   ├── screens/            # LoginScreen, DashboardScreen, ClientesScreen, AdministradoresScreen, LogsScreen, MetricasScreen
│       │       │   ├── theme/              # Color.kt, Tema.kt (Dark + Gold)
│       │       │   └── GymAdminApp.kt      # Raíz composable multiplataforma
│       │       └── viewmodel/              # App, Login, Dashboard, Clientes, Administradores, Logs, Metricas ViewModel
│       ├── commonTest/kotlin/com/gymadmin/app/
│       │   ├── modelos/FechaTest.kt        # Pruebas unitarias de Fecha
│       │   └── SharedCommonTest.kt         # Pruebas de validadores, CSV y dominio
│       ├── jvmMain/kotlin/com/gymadmin/app/plataforma/
│       │   └── Plataforma.jvm.kt           # Implementación actual JVM (E/S y reloj)
│       └── jvmTest/kotlin/com/gymadmin/app/
│           └── SharedLogicDesktopTest.kt   # Pruebas de integración en JVM
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
├── generador.kt                            # Script generador de datos sintéticos
├── DOCUMENTACION_AVANCE2.md                # Documentación técnica del avance GUI/KMP
├── README.md                               # Documentación oficial
├── LICENSE                                 # Licencia MIT
└── .gitignore
```

---

## 💾 Persistencia de Datos (CSV)

El sistema administra tres archivos CSV en la carpeta `data/` en codificación **UTF-8**. En JVM, `Plataforma.jvm.kt` (`resolverRutaDatos`) detecta automáticamente `data/` en la raíz o `../data` al ejecutar desde `:desktopApp:run` (también admite la propiedad `-Dgymadmin.data.dir=...`).

### Estructura de Archivos

- **`data/usuarios.csv`** (clientes y suscripciones):
```csv
Id,Nombre Completo,Suscripcion,Costo,FechaInicio,FechaFin
1,"La pollo",Mensual,20000.0,17/8/2027,16/9/2027
2,"Maximo Aguirre",Trimestral,110000.0,14/12/2027,13/3/2028
```

- **`data/administradores.csv`** (cuentas con acceso al panel):
```csv
Id,Nombre Completo,Usuario,Clave
1,"Iván Maldonado",return,1234
```
*(Si el archivo no existe al iniciar, `Gestor` crea una cuenta por defecto `admin` / `admin`.)*

- **`data/logs.csv`** (auditoría de eventos administrativos):
```csv
Fecha,Hora,Accion,Actor,Detalle
30/11/2026,23:55:35,LOGIN_EXITOSO,"return","Inicio de sesión exitoso de Iván Maldonado (ID 1)"
```

### Parser Robusto con Soporte para Comillas
[ValidadorDatos.kt](shared/src/commonMain/kotlin/com/gymadmin/app/core/ValidadorDatos.kt) implementa `parsearCamposCsv(linea)` caracter por caracter con bandera `dentroComillas`:
- Respeta textos delimitados por comillas dobles (como nombres o detalles con comas).
- Tolera filas malformadas mediante bloques `try-catch` en `Gestor` para que un registro dañado no interrumpa la carga del resto.

---

## 🖥 Interfaz Gráfica de Usuario y Modo CLI

La aplicación principal abre una ventana Desktop (`GymAdmin — Panel Administrativo`, `1280x800 dp`, mínimo `980x640`) estilizada con paleta **Dark + Gold** (`GymColors`), tema Material 3 (`GymAdminTheme`) e iconos vectoriales de Material Design (`Icons.Rounded.*`).

### Pantallas de la Interfaz Gráfica

| Pantalla | Archivo | Funcionalidades Clave |
|---|---|---|
| **Login** | `LoginScreen.kt` | Autenticación contra `administradores.csv`, botón para mostrar/ocultar contraseña, contador de intentos restantes y bloqueo por toda la ejecución actual tras **3 intentos fallidos**. |
| **Dashboard** | `DashboardScreen.kt` | Reloj y fecha del sistema actualizados en vivo, 5 tarjetas de indicadores reales (total de usuarios, activos, inactivos, suscripciones activas e inactivas) y tabla de distribución por plan. |
| **Clientes** | `ClientesScreen.kt` | Tabla conectada a `usuarios.csv`, búsqueda por `Nombre o ID`, `Solo nombre` o `Solo ID`, filtros (`Todos`, `Vigentes`, `Vencidas`), alta (`CREATE`), edición (`UPDATE`) mediante diálogo validado y baja (`DELETE`) con diálogo de confirmación. |
| **Administradores** | `AdministradoresScreen.kt` | Resumen de cuentas registradas/activas y listado con ID, usuario, nombre completo, último inicio de sesión (hidratado desde `logs.csv`) y estado, **sin exponer contraseñas**. |
| **Logs** | `LogsScreen.kt` | Bitácora cronológica inversa desde `logs.csv` con filtros por categoría (`Todos`, `Accesos`, `Clientes`, `Seguridad`) y búsqueda textual. |
| **Métricas** | `MetricasScreen.kt` | 6 indicadores financieros reales (total clientes, al día, morosos, tasa de morosidad, recaudación total acumulada y ticket promedio), desglose por plan y nota metodológica transparente sobre la fuente CSV. |

### Modo Consola Heredado (CLI)
Para quienes deseen revisar o ejecutar el flujo original en terminal, se conserva el REPL en `desktopApp/src/main/kotlin/com/gymadmin/app/cli/MainCli.kt` y `Menu.kt`, conectado directamente al mismo singleton `Gestor` con 7 opciones de menú (`[1]` listar usuarios, `[2]` inscribir cliente, `[3]` quitar cliente, `[4]` revisar morosos, `[5]` buscar cliente, `[6]` métricas financieras, `[7]` guardar y salir).

---

## 🚀 Instrucciones de Instalación y Ejecución

### Prerrequisitos
- **Java Development Kit (JDK):** Versión 17 o superior.
- **Gradle:** No requiere instalación previa; el proyecto incluye **Gradle Wrapper** (`gradlew` / `gradlew.bat`, Gradle 9.5.1).
- **IDE recomendado:** IntelliJ IDEA o Android Studio con soporte para Kotlin Multiplatform y Compose.

### Opción A: Ejecución desde IntelliJ IDEA (Recomendado)
1. Abrir **IntelliJ IDEA**.
2. Seleccionar **File** -> **Open...** y elegir la carpeta raíz del proyecto.
3. Esperar a que Gradle sincronice las dependencias de `:shared` y `:desktopApp`.
4. Para iniciar la **interfaz gráfica**, abrir `desktopApp/src/main/kotlin/com/gymadmin/app/main.kt` y hacer clic en **Run** junto a `fun main()`.
5. *(Opcional)* Para iniciar la **CLI clásica**, abrir `desktopApp/src/main/kotlin/com/gymadmin/app/cli/MainCli.kt` y ejecutar su `fun main()` con la raíz del proyecto como directorio de trabajo.

### Opción B: Ejecución y Pruebas por Consola (Gradle Wrapper)
Abrir una terminal (PowerShell en Windows o Bash en Linux/macOS) en la raíz del proyecto:

```powershell
# 1. Ejecutar la aplicación gráfica Desktop (Windows PowerShell)
.\gradlew.bat :desktopApp:run

# (En Linux / macOS)
./gradlew :desktopApp:run

# 2. Ejecutar las pruebas unitarias y de integración
.\gradlew.bat :shared:jvmTest check

# 3. Empaquetar instalador nativo (opcional: MSI, DMG o DEB según el SO)
.\gradlew.bat :desktopApp:packageDistributionForCurrentOS
```

---

## 🧩 Principios de POO Aplicados

| Principio | Dónde se aplica en el proyecto |
|---|---|
| **Abstracción** | Clase abstracta `Usuario` e interfaces `Imprimible`, `RepositorioLogs` y `ObservadorSistema`, definiendo contratos independientes de su implementación. |
| **Encapsulamiento** | Atributos privados (`private val/var`) en `Cliente`, `Administrador`, `Suscripcion`, `Fecha`, `Gestor`, `AuthService` y `CsvLogRepository`, con acceso controlado y protección de credenciales. |
| **Herencia** | `Cliente` y `Administrador` extienden `Usuario`, reutilizando `id`, `nombreCompleto` y la base de `resumenDatos()`. |
| **Polimorfismo** | Sobrescritura de `resumenDatos()` en `Cliente`, `Administrador` y `RegistroLog` (implementando `Imprimible`), además de `CsvLogRepository` implementando `RepositorioLogs` y los `ViewModel` implementando `ObservadorSistema`. |
| **Composición** | `Suscripcion` compone objetos `Fecha` para definir su vigencia; `ResumenDashboard` y `ResumenFinanciero` agrupan `DesglosePlan`. |
| **Agregación** | `Gestor` gestiona colecciones de `Cliente` y `Administrador`; `GymAdminFacade` coordina servicios y notifica a una colección de `ObservadorSistema`. |

---

## 🛠 Tecnologías y Requisitos

- **Lenguaje:** Kotlin `2.4.21` (Kotlin Multiplatform)
- **Framework UI:** Compose Multiplatform `1.12.2` + Material 3 (`1.12.0-alpha03`) + Material Icons Extended (`1.7.3`)
- **Arquitectura y Concurrencia:** `androidx.lifecycle` (`lifecycle-viewmodel-compose` / `lifecycle-runtime-compose` `2.11.0`) y `kotlinx-coroutines` (`1.11.0`)
- **Plataforma de Ejecución:** JVM 17+ (Compose Desktop en `:desktopApp`, target `jvm()` en `:shared` con `commonMain` libre de `java.*`)
- **Sistema de Construcción y Pruebas:** Gradle `9.5.1` (Kotlin DSL + Version Catalog), `kotlin-test`, `kotlinx-coroutines-test` y JUnit `4.13.2`
- **Control de Versiones:** Git

---

## 📄 Licencia

Este proyecto está bajo la Licencia **MIT** — ver el archivo [LICENSE](LICENSE) para más detalles.

---

## Declaración del uso de IA
```text
Nota: Se utilizaron herramientas de IA en el diseño y actualización de este material.
```
