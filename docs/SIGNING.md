# Firma de versiones

Las releases se firman en GitHub Actions con un keystore guardado como *secrets* del repositorio:
`KEYSTORE_B64` (keystore en Base64), `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.
El keystore nunca se sube al repositorio (`.gitignore` excluye `*.jks`).

**Importante:** guarda una copia del keystore y su contraseña fuera del PC (por ejemplo, en un gestor de contraseñas).
Si se pierde, las nuevas versiones no podrán instalarse encima de las anteriores.

Publicar una versión: crea la etiqueta `vX.Y.Z` en `main`; el CI compila, firma y publica `SmartTrainer-vX.Y.Z.apk`.
