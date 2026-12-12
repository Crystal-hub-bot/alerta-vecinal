# AlertaVecinal

Aplicación móvil nativa para Android desarrollada en **Kotlin** y **Jetpack Compose** bajo **Clean Architecture**, orientada al reporte ciudadano geolocalizado en tiempo real con soporte *offline-first* (caché local, preferencias persistentes y sincronización en la nube).

---

## Arquitectura del Proyecto

El proyecto implementa **Clean Architecture** combinada con el patrón **MVVM** y flujo de datos unidireccional (`StateFlow`), desacoplando las responsabilidades mediante inyección de dependencias con **Koin**:

- **`domain` (Capa de Dominio):** Modelos de negocio puros (`IncidentReport`, `UserPreferences`), interfaces de repositorio (`IncidentRepository`, `AuthRepository`, `PreferencesRepository`) y casos de uso (`CreateReportUseCase`, `GetNearbyIncidentsUseCase`, `ToggleVoteUseCase`).
- **`data` (Capa de Datos):**
  - `local`: Persistencia estructurada con **Room** (`AlertaVecinalDatabase`, `IncidentDao`, `IncidentEntity`) y preferencias del usuario con **Jetpack DataStore** (`alerta_vecinal_prefs`).
  - `remote`: Sincronización en tiempo real mediante **Cloud Firestore**, autenticación con **Firebase Authentication** y gestión de evidencia fotográfica.
  - `mapper` y `repository`: Transformación entre entidades de base de datos, documentos de Firestore y modelos de dominio, aplicando una estrategia *offline-first*.
- **`presentation` (Capa de Presentación):** Pantallas declarativas en **Jetpack Compose** (`feed`, `create`, `auth`, `preferences`) controladas por `ViewModel` y estados inmutables (`UiState`).
- **`di` (Inyección de Dependencias):** Módulos de Koin (`cloudModule`, `databaseModule`, `locationModule`, `repositoryModule`, `presentationModule`).

### Diagrama de Arquitectura

```mermaid
flowchart TD
    subgraph Presentation["Capa de Presentación (Jetpack Compose + MVVM)"]
        UI["IncidentsScreen / CreateReportScreen / LoginScreen / PreferencesScreen"]
        VM["ViewModels + StateFlow UiState"]
        UI <--> VM
    end

    subgraph Domain["Capa de Dominio (Kotlin Puro)"]
        UC["UseCases: CreateReport / GetNearbyIncidents / ToggleVote"]
        REPO_INT["Interfaces de Repositorio"]
        MODEL["Modelos: IncidentReport / UserPreferences"]
        UC --> REPO_INT
        UC --> MODEL
    end

    subgraph Data["Capa de Datos (Offline-First)"]
        REPO_IMPL["Implementaciones de Repositorio"]
        ROOM[("Room SQLite: AlertaVecinalDatabase")]
        DS[("Preferences DataStore")]
        FB[("Firebase: Auth + Cloud Firestore + Storage")]
        REPO_IMPL --> ROOM
        REPO_IMPL --> DS
        REPO_IMPL --> FB
    end

    DI["Koin DI Modules"] -.-> Presentation
    DI -.-> Domain
    DI -.-> Data

    VM --> UC
    REPO_IMPL -.-> REPO_INT
```

---

## Configuración de Credenciales y Ejecución

Por seguridad, el archivo de credenciales de Firebase no se incluye en el repositorio. Para ejecutar el proyecto:

1. Crea un proyecto en **Firebase Console** y registra una app Android con el `applicationId` correspondiente (`com.example.alertavecinal`).
2. Descarga el archivo **`google-services.json`** y colócalo dentro de la carpeta **`app/`** (`app/google-services.json`).
3. Activa **Authentication** (Correo electrónico/contraseña), **Cloud Firestore** y **Storage** en tu proyecto de Firebase.
4. Abre el proyecto en **Android Studio**, espera la sincronización de Gradle y ejecútalo en un emulador o dispositivo físico.

---

## Pruebas Unitarias

Para ejecutar las pruebas unitarias desde la terminal del proyecto:

```bash
./gradlew testDebugUnitTest
```
