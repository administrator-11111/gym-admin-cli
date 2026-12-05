# Sistema de Administración de Gimnasio (`GymAdmin`)

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.12.2-4285F4.svg?logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/compose-multiplatform/)
[![JVM](https://img.shields.io/badge/Platform-JVM%2017%2B-ED8B00.svg?logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Status](https://img.shields.io/badge/Status-Versi%C3%B3n%20Final%20(GUI%20KMP)-brightgreen.svg)]()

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
10. [Autores](#-autores)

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
- **Singleton — Creacional (`object Gestor` y `GymAdminFacade.instanciaPorDefecto`):** Garantiza una única fuente de verdad en memoria para clientes, administradores, contadores de IDs y estado de bloqueo por ejecución.
- **Facade — Estructural (`GymAdminFacade`):** Provee un punto de entrada unificado que oculta y coordina la lógica entre `Gestor`, `AuthService`, `MetricsService`, `ValidadorDatos` y `CsvLogRepository`.
- **Observer — De Comportamiento (`ObservadorSistema` y `EventoSistema`):** Propaga notificaciones (`DATOS_CARGADOS`, `CLIENTES_ACTUALIZADOS`, `ADMINISTRADORES_ACTUALIZADOS`, `LOGS_ACTUALIZADOS`, `SESION_ACTUALIZADA`) hacia todos los ViewModels suscritos sin acoplarlos entre sí.
- **MVVM + Flujo Unidireccional de Datos (UDF):** Cada pantalla observa un único `StateFlow` inmutable (`*UiState`) y delega todas las acciones al ViewModel correspondiente.

---

## 📊 Modelo de Dominio y Diagrama UML

El diagrama de clases UML definitivo se encuentra en la carpeta [`docs/`](docs/):

- **Imagen en alta resolución:** [docs/img/high-res.png](docs/img/high-res.png)
- **Diagrama vectorial (SVG):** [docs/img/uml.svg](docs/img/uml.svg)
- **Código fuente (Mermaid):** [docs/uml.mmd](docs/uml.mmd)

![Diagrama de Clases UML definitivo de GymAdmin](docs/img/high-res.png)

### Entidades y Contratos Principales
- **Contratos e Interfaces (`interfaces/`):** `Imprimible`, `RepositorioLogs`, `ObservadorSistema` y `EventoSistema`.
- **Modelos del Dominio (`modelos/`):** `Usuario` (clase abstracta base), `Administrador`, `Cliente`, `Suscripcion`, `Fecha` (calendario multiplataforma con validación de bisiestos), `RegistroLog`, `TipoAccionLog` y los DTOs de métricas (`ResumenDashboard`, `ResumenFinanciero`, `DesglosePlan`).
- **Servicios y Núcleo (`core/`, `services/`, `repositories/`):** `Gestor` (Singleton), `ValidadorDatos`, `Formateador`, `CsvLogRepository`, `AuthService`, `MetricsService` y `GymAdminFacade`.
- **Presentación (`viewmodel/`, `ui/`):** 7 ViewModels (`AppViewModel`, `LoginViewModel`, `DashboardViewModel`, `ClientesViewModel`, `AdministradoresViewModel`, `LogsViewModel`, `MetricasViewModel`) con sus respectivos `*UiState` y pantallas en Compose.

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
│   │   ├── high-res.png                    # Diagrama UML definitivo en alta resolución
│   │   ├── uml.svg                         # Diagrama UML definitivo en formato vectorial
│   │   └── UML.pdf                         # Exportación UML previa en PDF
│   └── uml.mmd                             # Código fuente Mermaid del UML definitivo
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

El sistema administra tres archivos CSV en la carpeta `data/` en codificación **UTF-8**. En JVM, `Plataforma.jvm.kt` (`resolverRutaDatos`) detecta automáticamente `data/` en la raíz o `../data` al ejecutar con Gradle (también admite la propiedad `-Dgymadmin.data.dir=...`).

### Estructura de Archivos

- **`data/usuarios.csv`** (clientes y suscripciones):
```csv
Id,Nombre Completo,Suscripcion,Costo,FechaInicio,FechaFin
1,"Ejemplo Socio",Mensual,25000.0,01/12/2026,01/01/2027
2,"Segundo Socio",Trimestral,65000.0,01/11/2026,01/02/2027
```

- **`data/administradores.csv`** (cuentas con acceso al panel):
```csv
Id,Nombre Completo,Usuario,Clave
1,"Administrador Ejemplo",admin_ejemplo,clave_ejemplo
```
*(Si el archivo no existe al iniciar, `Gestor` crea automáticamente un administrador inicial por defecto para permitir el primer acceso; para producción se recomienda configurar credenciales propias en el CSV local).*

- **`data/logs.csv`** (auditoría de eventos administrativos):
```csv
Fecha,Hora,Accion,Actor,Detalle
04/12/2026,10:30:00,LOGIN_EXITOSO,"admin_ejemplo","Inicio de sesión exitoso de Administrador Ejemplo (ID 1)"
```
*(Si `logs.csv` no existe al iniciar, `CsvLogRepository` lo crea automáticamente con su cabecera al registrar el primer evento).*

### Parser Robusto y Consistencia en Disco
[ValidadorDatos.kt](shared/src/commonMain/kotlin/com/gymadmin/app/core/ValidadorDatos.kt) implementa `parsearCamposCsv(linea)` caracter por caracter con bandera `dentroComillas`:
- Respeta textos delimitados por comillas dobles (como nombres o detalles con comas) y sanitiza comillas al guardar.
- Tolera filas malformadas mediante bloques `try-catch` en `Gestor` para que un registro dañado no interrumpa la carga del resto.
- Ante errores de escritura al editar (`actualizarCliente`) o eliminar (`quitarCliente`) en `usuarios.csv`, `Gestor` revierte el cambio en memoria (*rollback*) para evitar divergencias entre RAM y disco.

---

## 🖥 Interfaz Gráfica de Usuario y Modo CLI

La aplicación principal abre una ventana Desktop (`GymAdmin — Panel Administrativo`, `1280x800 dp`, mínimo `980x640`) estilizada con paleta **Dark + Gold** (`GymColors`), tema Material 3 (`GymAdminTheme`) e iconos vectoriales de Material Design (`Icons.Rounded.*`).

### Pantallas de la Interfaz Gráfica

| Pantalla | Archivo | Funcionalidades Clave |
|---|---|---|
| **Login** | `LoginScreen.kt` | Autenticación contra `administradores.csv` sobre fondo gráfico (`login_bg.jpeg`), botón para mostrar/ocultar contraseña, contador de intentos restantes y bloqueo por toda la ejecución actual tras **3 intentos fallidos**. |
| **Dashboard** | `DashboardScreen.kt` | Reloj y fecha del sistema actualizados en vivo, 5 tarjetas de indicadores reales (total de usuarios, activos, inactivos, suscripciones activas e inactivas) y tabla de distribución por plan. |
| **Clientes** | `ClientesScreen.kt` | Tabla conectada a `usuarios.csv`, búsqueda por `Nombre o ID`, `Solo nombre` o `Solo ID`, filtros (`Todos`, `Vigentes`, `Vencidas`), alta (`CREATE`), edición (`UPDATE`) mediante diálogo validado, baja (`DELETE`) con diálogo de confirmación y avisos visuales (`BannerMensaje`). |
| **Administradores** | `AdministradoresScreen.kt` | Vista de consulta segura con resumen de cuentas registradas/activas y listado con ID, usuario, nombre completo, último inicio de sesión (hidratado desde `logs.csv`) y estado, **sin exponer contraseñas**. |
| **Logs** | `LogsScreen.kt` | Bitácora cronológica inversa desde `logs.csv` con filtros por categoría (`Todos`, `Accesos`, `Clientes`, `Seguridad`) y búsqueda textual. |
| **Métricas** | `MetricasScreen.kt` | 6 indicadores financieros reales (total clientes, al día, morosos, tasa de morosidad, recaudación total acumulada y ticket promedio), desglose por plan y nota metodológica transparente sobre la fuente CSV. |

### Modo Consola Heredado (CLI)
Como referencia funcional de la primera versión, se conserva en código el módulo CLI (`desktopApp/src/main/kotlin/com/gymadmin/app/cli/MainCli.kt` y `Menu.kt`), conectado al mismo singleton `Gestor` con 7 opciones de menú (`[1]` listar usuarios, `[2]` inscribir cliente, `[3]` quitar cliente, `[4]` revisar morosos, `[5]` buscar cliente, `[6]` métricas financieras, `[7]` guardar y salir). La ejecución principal del sistema corresponde íntegramente a la interfaz gráfica Desktop.

---

## 🚀 Instrucciones de Instalación y Ejecución

### Prerrequisitos
- **Java Development Kit (JDK):** Versión 17 o superior.
- **Gradle:** No requiere instalación previa; el proyecto incluye **Gradle Wrapper** (`gradlew` / `gradlew.bat`, Gradle 9.5.1).
- **IDE recomendado:** IntelliJ IDEA o Android Studio con soporte para Kotlin Multiplatform y Compose.

### Pasos de Instalación y Ejecución

1. **Clonar el repositorio:**
```bash
git clone https://github.com/administrator-11111/gym-admin-cli.git
cd gym-admin-cli
```

2. **Abrir el proyecto:**
   - Desde **IntelliJ IDEA** o **Android Studio**: seleccionar **File -> Open...** y elegir la carpeta raíz `gym-admin-cli`.
   - O bien abrir una terminal (PowerShell / CMD) directamente en la raíz del proyecto.

3. **Sincronizar Gradle (si utilizas IDE):**
   - Esperar a que Gradle sincronice las dependencias de `:shared` y `:desktopApp`.

4. **Ejecutar la aplicación:**
   Desde la raíz del proyecto en Windows (PowerShell o CMD):
```powershell
.\gradlew.bat run
```
   *(También puedes iniciar la interfaz gráfica desde IntelliJ IDEA ejecutando `fun main()` en `desktopApp/src/main/kotlin/com/gymadmin/app/main.kt`).*

### Verificación y Pruebas (Opcional)
Para compilar ambos módulos y ejecutar la suite de verificación configurada en Gradle:
```powershell
.\gradlew.bat check
```

---

## 🧩 Principios de POO Aplicados

| Principio | Dónde se aplica en el proyecto |
|---|---|
| **Abstracción** | Clase abstracta `Usuario` e interfaces `Imprimible`, `RepositorioLogs` y `ObservadorSistema`, definiendo contratos independientes de su implementación. |
| **Encapsulamiento** | Atributos privados (`private val/var`) en `Cliente`, `Administrador`, `Suscripcion`, `Fecha`, `Gestor`, `AuthService` y `CsvLogRepository`, con acceso controlado y protección de credenciales. |
| **Herencia** | `Cliente` y `Administrador` extienden `Usuario`, reutilizando `id`, `nombreCompleto` y la base de `resumenDatos()`. |
| **Polimorfismo** | Sobrescritura de `resumenDatos()` en `Cliente`, `Administrador` y `RegistroLog` (implementando `Imprimible`), además de `CsvLogRepository` implementando `RepositorioLogs` y los `ViewModel` implementando `ObservadorSistema`. |
| **Composición** | `Cliente` compone su `Suscripcion` actual; `Suscripcion` compone objetos `Fecha` para definir su vigencia; `ResumenDashboard` y `ResumenFinanciero` agrupan `DesglosePlan`. |
| **Agregación** | `Gestor` gestiona colecciones de `Cliente` y `Administrador`; `GymAdminFacade` coordina servicios y notifica a una colección de `ObservadorSistema`. |

---

## 🛠 Tecnologías y Requisitos

- **Lenguaje:** Kotlin `2.4.21` (Kotlin Multiplatform)
- **Framework UI:** Compose Multiplatform `1.12.2` + Material 3 (`1.12.0-alpha03`) + Material Icons Extended (`1.7.3`)
- **Arquitectura y Concurrencia:** `androidx.lifecycle` (`lifecycle-viewmodel-compose` / `lifecycle-runtime-compose` `2.11.0`) y `kotlinx-coroutines` (`1.11.0`, `core` y `swing`)
- **Plataforma de Ejecución:** JVM 17+ (Compose Desktop en `:desktopApp`, target `jvm()` en `:shared` con `commonMain` libre de `java.*`)
- **Sistema de Construcción y Pruebas:** Gradle `9.5.1` (Kotlin DSL + Version Catalog), `kotlin-test` y `kotlinx-coroutines-test`
- **Control de Versiones:** Git

---

## 👥 Autores

Equipo de desarrollo — **Programación Avanzada**, Universidad Católica del Maule (UCM):

- **Iván Maldonado Rodríguez**
- **Lucas Sierra Aguirre**
- **Alonso López Riquelme**
- **Yeral Mendez Torres**

---

## 📄 Licencia

Este proyecto está bajo la Licencia **MIT** — ver el archivo [LICENSE](LICENSE) para más detalles.

---

## Declaración del uso de IA
```text
Nota: Se utilizaron herramientas de IA en el diseño y actualización de este material.
```
