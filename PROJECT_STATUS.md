# Estado del proyecto

## Implementado (código escrito)
Todo lo descrito en el README: onboarding, motor de rutinas, progresión, entrenamiento en vivo persistente, temporizador semáforo, alternativas por máquina ocupada, Arm Growth Program, 171 ejercicios en 5 idiomas, mapa anatómico, calendario, estadísticas, nutrición, voz, notificaciones, exportación/importación, borrado, biometría, CI.

## Verificación
- El entorno donde se escribió el código no tenía Android SDK ni acceso a Maven de Google: **la primera compilación real ocurre en GitHub Actions**. Este archivo se actualiza con los resultados reales del CI.
- Pruebas unitarias: 30+ casos en `app/src/test` (motor, catálogo, temporizador, seguridad, nutrición).
- Prueba instrumentada de Room en emulador (job `instrumented`).

## Limitaciones reales
- **Videos**: no se incluyen; no se verificaron URLs con licencia compatible. Cada ficha muestra guía textual original + ilustración esquemática e indica que no hay video. Media3 no se agregó por no haber contenido que reproducir.
- **Health Connect**: no implementado en v0.1 (opcional en el encargo).
- Ilustraciones anatómicas esquemáticas (no anatómicamente detalladas).
- Gráficas sin interacción táctil (tooltips) por ahora.
- Capturas de pantalla reales: pendientes del primer APK.

## Próximas tareas
Health Connect, videos con licencia CC verificada, gráficas interactivas, tests de UI Compose, firma de release.
