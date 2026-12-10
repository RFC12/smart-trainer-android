# Arquitectura
Clean Architecture ligera en un módulo `:app`, MVVM con StateFlow, Hilt para DI.

- `domain/model` — modelos puros y serializables (perfil, plan, ejercicio, textos `LText` en 5 idiomas).
- `domain/engine` — lógica pura y testeable: `RoutineGenerator`, `ProgressionEngine`, `RestCalculator`, `RestTimerState`, `RecoveryEstimator`, `SafetyRules`, `Nutrition`.
- `data/catalog` — biblioteca offline (171 ejercicios, técnica por patrón de movimiento, nombres de músculos y equipos).
- `data/db` — Room (sesiones, series, medidas, fotos), esquema exportado en `app/schemas`.
- `data/repo` — `AppRepository` (DataStore: ajustes, perfil, plan, entrenamiento activo en JSON) y `BackupManager`.
- `platform` — TTS (`VoiceCoach`), vibración/sonido, notificaciones y WorkManager.
- `ui` — Compose + Navigation; ViewModels por área.

**Persistencia del entrenamiento**: cada acción reescribe `ActiveWorkout` en DataStore; el temporizador guarda solo marcas de tiempo absolutas, así que rotación, cierre del proceso o pantalla bloqueada no lo afectan. Un `OneTimeWorkRequest` notifica el fin del descanso en segundo plano. No hay servicios en primer plano permanentes.

**Idiomas**: `AppCompatDelegate.setApplicationLocales` (por app, persiste en Android ≤12 con `AppLocalesMetadataHolderService`; `generateLocaleConfig` para Android 13+).
