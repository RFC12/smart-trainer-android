# Estado del proyecto

## Implementado (código escrito)
Todo lo descrito en el README: onboarding, motor de rutinas, progresión, entrenamiento en vivo persistente, temporizador semáforo, alternativas por máquina ocupada, Arm Growth Program, 171 ejercicios en 5 idiomas, mapa anatómico, calendario, estadísticas, nutrición, voz, notificaciones, exportación/importación, borrado, biometría, CI.

## Verificación
Resultados reales en GitHub Actions (10 dic 2026):
- **Compilación**: `assembleDebug` y `assembleDebugAndroidTest` ✅
- **Pruebas unitarias**: 32/32 ✅ (motor de rutinas, progresión, descansos, temporizador rojo/amarillo/verde y su persistencia, seguridad, nutrición, catálogo).
- **Android Lint**: 0 errores ✅
- **Prueba instrumentada** (Room, emulador API 30) ✅
- **Prueba de humo en dispositivo**: APK instalado en emulador API 34 (Pixel 6); onboarding completo → plan generado → las 5 pestañas abren; idiomas es/en/pt/fr/ja verificados con capturas.

## Errores encontrados y corregidos
1. Llamadas `@Composable` dentro de lambdas de `joinToString` (6 errores de compilación).
2. El recorte por tiempo de sesión no quitaba ejercicios secundarios → días de 40 min excedían el tiempo (detectado por prueba).
3. Lint `MissingPermission` en notificaciones → verificación explícita del permiso.
4. Textos que se partían en pantallas estrechas (barra inferior, botones).

## No verificado todavía
- Flujo completo de entrenamiento en vivo y temporizador en dispositivo (solo con pruebas unitarias de la lógica).
- Voz TTS, notificaciones con pantalla bloqueada, biometría e importación/exportación en hardware real.

## Limitaciones reales
- **Videos**: no se incluyen; no se verificaron URLs con licencia compatible. Cada ficha muestra guía textual original + ilustración esquemática e indica que no hay video. Media3 no se agregó por no haber contenido que reproducir.
- **Health Connect**: no implementado en v0.1 (opcional en el encargo).
- Ilustraciones anatómicas esquemáticas (no anatómicamente detalladas).
- Gráficas sin interacción táctil (tooltips) por ahora.
- Capturas de pantalla reales: pendientes del primer APK.

## Próximas tareas
Health Connect, videos con licencia CC verificada, gráficas interactivas, tests de UI Compose, firma de release.
