# Firmar versiones de producción
El repositorio publica un APK **de depuración**. Para producción:
1. `keytool -genkeypair -v -keystore release.jks -keyalg RSA -keysize 4096 -validity 10000 -alias smarttrainer` (fuera del repositorio).
2. Guarda el keystore en Base64 y las contraseñas como *GitHub Secrets* (`KEYSTORE_B64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`).
3. En CI decodifica el keystore a un archivo temporal y pasa los valores a `signingConfigs.release` mediante variables de entorno. Nunca subas `.jks` ni `keystore.properties` (ya están en `.gitignore`).
