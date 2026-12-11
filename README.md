# Smart Trainer · Android

Entrenador personal digital **offline, gratuito y sin cuentas** para gimnasio y casa. Kotlin + Jetpack Compose + Material 3.
Idiomas: **Español · English · Português · Français · 日本語** (interfaz, 171 fichas de ejercicios y voz TTS).

> Proyecto independiente. No está afiliado a Smart Fit ni a ninguna cadena de gimnasios.
> No sustituye a profesionales sanitarios ni a entrenadores cualificados.

## Capturas reales (emulador Pixel 6)
| Inicio | Entrenar | Ejercicios | Perfil | 日本語 | English |
|---|---|---|---|---|---|
| ![](docs/screenshots/03_home_es.png) | ![](docs/screenshots/05_train_es.png) | ![](docs/screenshots/06_exercises_es.png) | ![](docs/screenshots/08_profile_es.png) | ![](docs/screenshots/09_home_ja.png) | ![](docs/screenshots/10_train_en.png) |

Las capturas se generan con el flujo `Screenshots` de GitHub Actions instalando el APK real en un emulador.

## Funciones
- **Onboarding visual** de 10 pasos sin teclado (tarjetas, steppers, silueta anatómica, calendario) con flujo de seguridad para menores y condiciones médicas.
- **Motor determinista** basado en reglas: splits Full Body, Torso/Pierna, PPL, PPL+UL, PPL×2, casa y especialización de brazos (2–6 días). Cada ejercicio explica *por qué* fue elegido.
- **Doble progresión** con RIR, detección de estancamiento y descargas; nunca sube peso con dolor, mala técnica o sin tu confirmación.
- **Entrenamiento en vivo** con guardado continuo (sobrevive cierre de proceso), máquina ocupada → alternativas biomecánicas, añadir/quitar series, reporte de molestias con reglas de seguridad.
- **Temporizador semáforo** rojo/amarillo/verde basado en reloj de pared, notificación al terminar con pantalla apagada, ±15/30 s, pausa, reinicio, voz, vibración y sonido.
- **Arm Growth Program**: volumen de brazos repartido, medidas en reposo/contracción, comparaciones a 30/60/90 días, fotos privadas.
- **Mapa anatómico** con recuperación estimada, calendario semanal/mensual con sesiones movibles, estadísticas con filtros de 7 días a 1 año.
- **Nutrición general** (Mifflin-St Jeor solo adultos), exportación JSON/CSV, importación validada, borrado total, bloqueo biométrico.

## Compilar
Requisitos: JDK 17 y Android SDK 35.
```bash
./gradlew testDebugUnitTest lintDebug assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Instalar
Descarga `smart-trainer-debug.apk` de la última *Release* o del artefacto de GitHub Actions, permite "instalar apps desconocidas" y ábrelo. Android 8.0+.

## Documentación
- [Arquitectura](docs/ARCHITECTURE.md) · [Algoritmo de entrenamiento](docs/ALGORITHM.md) · [Privacidad](docs/PRIVACY.md) · [Firma de versiones](docs/SIGNING.md) · [Estado del proyecto](PROJECT_STATUS.md)

Licencia MIT.
