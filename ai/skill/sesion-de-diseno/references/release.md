# Release

## Antes (tarea de Claude Code)
- Firma con datos fuera del repositorio (`keystore.properties`, que solo se usa si existe, y la llave en otra carpeta). Un error claro si falta una clave, sin imprimir valores.
- `versionName` y `versionCode` subidos; artefacto con nombre `App-X.Y.Z.apk`.
- Comprobar firma, que no sea depurable, la huella del certificado (igual a la de la versión anterior; si no, detenerse) y la suma SHA-256.
- `docs/release/vX.Y.Z.md` solo con lo nuevo; README: Instalar (versión, suma y enlace), Estado y conteos de pruebas.
- Claude Code **no** fusiona a `main`, no etiqueta ni publica: deja los comandos.

## Primera release
Añade LICENSE (pregúntale al dueño cuál), README con capturas en `docs/readme/`, `docs/arquitectura.md`, la descripción del repositorio y las etiquetas (`gh repo edit --description … --add-topic …`).

## Comandos para el dueño
```bash
git switch main
git merge --ff-only development      # o fusionar el PR
git push origin main
git tag -a vX.Y.Z -m "App X.Y.Z"
git push origin vX.Y.Z
gh release create vX.Y.Z <ruta-del-apk> --title "App X.Y.Z" --notes-file docs/release/vX.Y.Z.md
git switch development
```
Antes de publicar, que compare la suma (`Get-FileHash … -Algorithm SHA256` en Windows) con la de los documentos. No debe recompilar: la compilación puede no ser reproducible.
