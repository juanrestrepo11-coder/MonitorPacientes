# 🩺 Monitor Pacientes — Proyecto Integrador Final

Aplicación Android modular en **Kotlin** y **Jetpack Compose** que aplica la arquitectura **MVVM**, navegación por pestañas con **NavigationBar (Material 3)**, persistencia local con **Room (SQLite)**, consumo de una API REST con **Retrofit + Corrutinas** y lectura del **acelerómetro** con `SensorManager`.

**Curso:** Desarrollo de Aplicativos Móviles (EE053) — Universidad Tecnológica de Pereira

## 👥 Integrantes

| Nombre completo | Código |
|---|---|
| Andrés Felipe Restrepo Parra | 1107838965 |
| _(Nombre completo del compañero, si es en pareja)_ | _(código)_ |

---

## 📱 Descripción funcional

La app tiene una pantalla principal con un `Scaffold` y una barra inferior (`NavigationBar`) con 3 pestañas:

### 📍 1. Monitoreo físico (Sensores)
- Lee el **acelerómetro** (`Sensor.TYPE_ACCELEROMETER`) en tiempo real y muestra los ejes **X, Y, Z** en m/s², la magnitud `|a| = √(x²+y²+z²)` y si el dispositivo está en reposo o en movimiento.
- Barras por eje (rango ±2g) y una **gráfica en tiempo real** de las últimas 120 muestras dibujada con `Canvas`.
- **Eficiencia energética:** el listener se registra dentro de un `DisposableEffect`:
  - Al **entrar** a la pestaña → `registerListener(...)`.
  - Al **cambiar de pestaña** → `onDispose { unregisterListener(...) }`.
  - Al **minimizar la app** → un `LifecycleEventObserver` libera el sensor en `ON_PAUSE` y lo vuelve a registrar en `ON_RESUME`.
  - Un indicador en pantalla muestra *“Sensor activo”* / *“Sensor liberado”* (y en Logcat, filtro `MonitoreoScreen`, se ven los mensajes `REGISTRADO` / `LIBERADO`).

### 💾 2. Gestión local de pacientes (Room)
- Formulario con **nombre, edad, documento, teléfono y diagnóstico**, con validaciones (campos obligatorios, edad 0–120, documento único).
- `LazyColumn` con los pacientes guardados en SQLite y un botón 🗑️ para **eliminar cada registro** (con diálogo de confirmación).
- La lista es **reactiva**: el `@Query` retorna `Flow`, el ViewModel lo convierte en `StateFlow` con `stateIn` y la vista lo recolecta con `collectAsStateWithLifecycle()`. Al insertar o borrar, la lista se actualiza sola.

### 🌐 3. Consultas y reportes en red (Retrofit)
- Cliente Retrofit con `GsonConverterFactory` apuntando a **JSONPlaceholder** (`https://jsonplaceholder.typicode.com/`).
- `@GET("posts")` → obtiene la lista de reportes. `@POST("posts")` → publica un reporte nuevo (el servidor responde `201` con `id = 101`; como JSONPlaceholder no guarda de verdad, el reporte creado se agrega al inicio de la lista).
- Ambas son funciones `suspend` llamadas desde `viewModelScope`.
- El ViewModel maneja una `sealed interface ReporteUiState` con los estados **Cargando ⏳**, **Exito ✅** y **Error ❌** (sin internet, error HTTP, error inesperado), con botón *Reintentar*.

---

## 🏗️ Arquitectura MVVM

```
app/src/main/java/com/utp/monitorpacientes/
├── MainActivity.kt
├── model/
│   ├── LecturaAcelerometro.kt     # muestra del sensor (x, y, z, magnitud)
│   └── Reporte.kt                 # modelo del JSON /posts
├── data/
│   ├── local/
│   │   ├── PacienteEntity.kt      # @Entity  (tabla "pacientes")
│   │   ├── PacienteDao.kt         # @Dao: @Insert, @Query -> Flow, @Delete
│   │   ├── AppDatabase.kt         # @Database (singleton)
│   │   └── PacienteRepository.kt
│   └── remote/
│       ├── ApiService.kt          # @GET / @POST suspend
│       ├── RetrofitClient.kt      # Retrofit + Gson + OkHttp logging
│       └── ReporteRepository.kt
├── viewmodel/
│   ├── SensorViewModel.kt         # StateFlow<SensorUiState>
│   ├── PacienteViewModel.kt       # StateFlow<List<PacienteEntity>> + formulario
│   └── ReporteViewModel.kt        # sealed interface ReporteUiState / EnvioState
├── view/
│   ├── MonitoreoScreen.kt         # DisposableEffect + SensorManager
│   ├── PacientesScreen.kt         # formulario + LazyColumn
│   ├── ReportesScreen.kt          # Cargando / Exito / Error
│   └── theme/Theme.kt
└── navigation/
    ├── Pantalla.kt                # rutas e íconos de las pestañas
    └── AppNavigation.kt           # Scaffold + NavigationBar + NavHost
```

### Diagrama del flujo de datos

```mermaid
flowchart LR
    subgraph VIEW["View (Jetpack Compose)"]
        M[MonitoreoScreen]
        P[PacientesScreen]
        R[ReportesScreen]
    end

    subgraph VM["ViewModel"]
        SVM[SensorViewModel]
        PVM[PacienteViewModel]
        RVM[ReporteViewModel]
    end

    subgraph DATA["Data / Model"]
        SM[(SensorManager<br/>acelerómetro)]
        REPO1[PacienteRepository]
        DAO[PacienteDao]
        DB[(Room / SQLite)]
        REPO2[ReporteRepository]
        API[ApiService<br/>Retrofit]
        NET[(JSONPlaceholder<br/>REST API)]
    end

    SM -- "SensorEvent (DisposableEffect)" --> M
    M -- "onNuevaLectura(x,y,z)" --> SVM
    SVM -- "StateFlow#lt;SensorUiState#gt;" --> M

    P -- "guardar() / eliminar()" --> PVM
    PVM -- "suspend insertar/eliminar" --> REPO1 --> DAO --> DB
    DB -- "Flow#lt;List#lt;PacienteEntity#gt;#gt;" --> DAO
    PVM -- "StateFlow (stateIn)" --> P

    R -- "cargarReportes() / publicarReporte()" --> RVM
    RVM -- "suspend GET / POST" --> REPO2 --> API --> NET
    NET -- "JSON (Gson)" --> API
    RVM -- "Cargando | Exito | Error" --> R
```

**Regla del patrón:** la vista solo *observa estado* y *envía eventos*; el ViewModel tiene la lógica y el estado; los repositorios son los únicos que hablan con Room y con Retrofit.

### Navegación sin pérdida de estado
- Los tres ViewModels se crean en `AppNavigation` (fuera del `NavHost`), así quedan ligados a la Activity: al ir y volver de una pestaña los datos siguen ahí (y también al rotar la pantalla).
- Cada clic en la `NavigationBar` navega con `popUpTo(startDestination) { saveState = true }`, `launchSingleTop = true` y `restoreState = true`, que guarda y restaura el scroll y los `rememberSaveable` de cada pestaña.

---

## 📸 Evidencias

Pruebas realizadas en un **Samsung Galaxy A01 (SM-A015M, Android 12)**.

### 📍 Pestaña 1 — Monitoreo (acelerómetro)

| Lecturas X, Y, Z y señal en tiempo real | Sensor activo (escuchando) |
|:---:|:---:|
| <img src="docs/capturas/monitoreo.jpg" width="250"> | <img src="docs/capturas/monitoreo_estado.jpg" width="250"> |

**Liberación del sensor con `DisposableEffect`** (Logcat, filtro `tag:MonitoreoScreen`): al cambiar de pestaña o minimizar la app el acelerómetro se libera, y al volver se registra de nuevo.

![Logcat sensor](docs/capturas/logcat_sensor.png)

> Que a veces aparezca "LIBERADO" dos veces seguidas es esperado: al cambiar de pestaña primero llega `ON_PAUSE` del ciclo de vida de la pestaña y luego se ejecuta `onDispose`. `unregisterListener` sobre un listener ya liberado no tiene efecto.

### 💾 Pestaña 2 — Pacientes (Room / SQLite)

| Formulario de registro | Lista reactiva (`Flow`) | Eliminación con confirmación |
|:---:|:---:|:---:|
| <img src="docs/capturas/pacientes_formulario.jpg" width="250"> | <img src="docs/capturas/pacientes.jpg" width="250"> | <img src="docs/capturas/pacientes_eliminar.jpg" width="250"> |

Los pacientes se conservan al cerrar y volver a abrir la app (persistencia en SQLite).

### 🌐 Pestaña 3 — Reportes (Retrofit + Corrutinas)

| Éxito: `GET /posts` (100) | Nuevo reporte (`POST`) | Reporte publicado (id 101) | Error: sin conexión |
|:---:|:---:|:---:|:---:|
| <img src="docs/capturas/reportes.jpg" width="200"> | <img src="docs/capturas/reportes_post_formulario.jpg" width="200"> | <img src="docs/capturas/reportes_post.jpg" width="200"> | <img src="docs/capturas/reportes_error.jpg" width="200"> |

El estado **Error ❌** se probó con el modo avión activado; el botón *Reintentar* vuelve a hacer la petición (estado **Cargando ⏳**) y regresa a **Exito ✅**.

---

## 🛠️ Tecnologías

| Componente | Versión |
|---|---|
| Kotlin | 2.0.21 |
| Android Gradle Plugin | 8.7.3 (Gradle 8.9) |
| Compose BOM / Material 3 | 2024.12.01 |
| Navigation Compose | 2.8.5 |
| Room (KSP) | 2.6.1 |
| Retrofit + Gson | 2.11.0 |
| Corrutinas | 1.9.0 |
| minSdk / targetSdk | 24 / 35 |

## ▶️ Cómo ejecutarlo

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/Anfere28/MonitorPacientes.git
   ```
2. Abrir la carpeta en **Android Studio** y esperar el *Gradle Sync*.
3. Ejecutar en un teléfono físico (recomendado para el acelerómetro) o en un emulador.
   En el emulador, el acelerómetro se mueve desde **Extended Controls (⋯) → Virtual sensors**.
4. La pestaña de Reportes necesita conexión a internet.

## 🌱 Historial de commits

El proyecto sigue la convención **Conventional Commits** (`feat:`, `fix:`, `refactor:`, `docs:`). Ver el historial con:

```bash
git log --oneline
```
