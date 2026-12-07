# Tarea 14 · Arreglo del deslizar y primera release

**Estado:** esperando revisión
**Escrita:** 2026-12-06 · sesión de diseño
**Rama:** `development`. En worktree: actualízalo con `origin/development` antes de empezar y al final sube tu rama a `origin development`.
**Grafo:** 1.20.0 · **Spec Kit:** Parte A es un error (spec corta: `/speckit-converge` sobre `specs/013-movimiento/`); la Parte B no lleva spec.
**Ponytail:** off mientras escribes la spec corta de la Parte A; full el resto.
**Dispositivo:** emulador; si el Redmi aparece en adb, instálale la versión firmada al final.

## Respuestas a la tarea 13
- **Aprobada.** Brian juzga las animaciones en el Redmi aparte; sus ajustes llegan como una tarea corta si hacen falta.
- Brian decidirá solo (no es parte de esta tarea) si repetir y aleatorio llevan un punto activo.

## Paso 0 · Comprobación
- `git log --oneline -3` incluye `docs: sesión de diseño tarea 14`. Si no, detente.

---
## Parte A · Al deslizar la carátula, la anterior reaparece (error)
**Lo que ve Brian** (video `rola_bug_2.mp4`, 24 cuadros por segundo): deslizando la carátula de Reproduciendo para cambiar de canción, la carátula **A** sale con el dedo y la zona queda vacía unos 4 cuadros; luego **A vuelve a aparecer en el centro a ~40 % de opacidad** (cuadros 10–11) mientras se funde hacia **B**. Con los botones anterior/siguiente no pasa: ahí el fundido cruzado A→B es limpio.
**Causa probable (confírmala en el código):** el desplazamiento del deslizamiento pertenece al contenedor de la carátula y se reinicia a 0 al cambiar de canción; el `AnimatedContent`/`Crossfade` sigue dibujando la A saliente en su sitio original, ya sin desplazamiento. Revisa también la mini tarjeta (DEC-04), que cambia de canción con el mismo gesto.
**Comportamiento correcto (DEC-28 `pulido_2026_12.deslizar_carátula`):**
- Si el deslizamiento llega al umbral, la carátula que sale **se va con el dedo y no vuelve a dibujarse** (ni en el centro, ni con fundido). La nueva entra con el fundido de 350 ms de siempre, sin desplazamiento, como con los botones.
- Si no llega al umbral, la carátula regresa con el resorte y no cambia nada.
- Título, artista y colores siguen con sus fundidos actuales (se ven bien en el video).
- Funciona igual deslizando a la izquierda (siguiente) y a la derecha (anterior), con «reducir movimiento» (sin desplazamiento, fundido de 100 ms) y al deslizar dos veces seguidas rápido.
**Qué hacer:** `/speckit-converge` en `specs/013-movimiento/` (Ponytail off), commit `docs(spec): 013 deslizar sin reaparecer`; pide a Brian pasar Ponytail a full; arregla en un commit `fix(player)`. Prueba Compose si es posible (con el reloj de pruebas, que en ningún cuadro la carátula saliente esté dibujada cerca del centro tras confirmar el deslizamiento); si no, explica por qué no y deja la verificación a mano en el reporte. Capturas o cuadros extraídos de un video del emulador (`adb shell screenrecord`, `ffmpeg` si está) en `t14-deslizar-antes.png` / `t14-deslizar-despues.png`.

---
## Parte B · Primera release 1.0.0 (DEC-37)
### Qué prepara Brian antes (revisa en el Paso B0; no lo hagas tú)
- Generar la llave de firma **fuera del repositorio** y crear `keystore.properties` en la raíz (ya está en `.gitignore`). **No lo leas, abras, imprimas ni copies** (INV-03). Solo comprueba que existe con `test -e keystore.properties` (o `Test-Path`).
- Si **no** existe `keystore.properties`, detente en la Parte B, haz solo la Parte A y avisa a Brian en el reporte.

### B1 · Firma y versión
- `app/build.gradle.kts`: `signingConfigs.release` que lea `keystore.properties` (claves `storeFile`, `storePassword`, `keyAlias`, `keyPassword`) con `java.util.Properties` **solo si el archivo existe** (sin él, `debug` y `perfil` siguen compilando igual). `release` usa esa firma.
- `versionName = "1.0.0"`, `versionCode = 1`. Nombre del APK de salida `Rola-1.0.0.apk` si es fácil con la API de AGP; si no, renómbralo al copiarlo.
- `perfil` sigue firmando con la llave de depuración (no cambies su definición).

### B2 · Construir y verificar
1. `./gradlew :app:assembleRelease`. R8 y recortes de recursos ya activos en `release`; si algo falla por R8 (clases quitadas), corrige las reglas de `app/proguard-rules.pro` y explica en el reporte qué hacía falta.
2. Verifica el APK **sin imprimir secretos**: `apksigner verify --print-certs` (solo huella SHA-256 del certificado), que **no** sea depurable (`aapt dump badging`: sin `application-debuggable`), peso del APK, `minSdk` 30 y `targetSdk` 37, y la suma SHA-256 del archivo (`Get-FileHash` en PowerShell o `sha256sum`).
3. Instálalo en el emulador (desinstala antes cualquier versión de prueba: la firma cambia y se pierden sus datos) y haz una pasada completa: onboarding, permiso de audio, escaneo, reproducir, cola, favoritas, listas, buscar con recientes, letras (con LRCLIB apagado y encendido), borrar historial con «Deshacer», agregar el widget y usar sus tres botones, tema claro/oscuro, reanudar con `KEYCODE_MEDIA_PLAY` tras `am stop-app`. **La release usa R8: comprueba especialmente el widget (regla de WorkManager) y las letras (red y análisis).**
4. Si Maestro está instalado, corre los flujos de `.maestro/` sobre la versión firmada o `debug` y anota cuáles pasaron.
5. Si el Redmi aparece en adb, instala el APK firmado y repite la pasada corta (widget, audífonos con la app cerrada).

### B3 · README y documentos del repositorio
El README debe seguir el **formato del README de End Security** (el de Brian): título y una línea, insignias, imagen de portada, «Problema que resuelve», «Responsabilidades principales de la app» con fila de capturas, diagramas Mermaid, «Flujo general», «Estructura interna» (carpetas y tablas de Room), «Comunicación con otros servicios», «Decisiones técnicas», «Privacidad y límites» (lo que protege y lo que no), «Instalar» con suma y huella, «Desarrollo local», «Pruebas», «Cómo se construyó», «Estado», «Autor» y «Licencia». La base ya está escrita en `ai/handoff/release/README-propuesta.md`: úsala y respeta su orden y su tono (español, frases cortas, listas).
- **Verifica cada afirmación contra el código** y reemplaza todos los marcadores `[[…]]`: versiones (Kotlin, AGP), nombres reales de carpetas y de tablas de Room, permisos del manifiesto, comandos de Gradle, números de pruebas (cuéntalos de la última corrida), tipografías y su licencia, y los flujos de Maestro que existan. Si algo del README no se cumple en la app, quítalo; no inventes funciones.
- **Imágenes** en `docs/readme/` (no `docs/capturas`), con estos nombres: `portada.png`, `biblioteca.png`, `reproduciendo.png`, `letras.png`, `buscar.png`, `ajustes.png` y `widget.png`. Tómalas de la versión actual (oscuro; con las canciones de prueba, sin datos personales). `portada.png` es una sola imagen (~1600 px de ancho) con cinco pantallas en fila sobre fondo oscuro: arma la composición con lo que haya a mano (Python con Pillow, ImageMagick); si no hay forma, usa solo la fila de capturas y quita la línea de la portada. Cada imagen de pantalla, máximo 200 KB (≈ 540 px de ancho); la portada, máximo 500 KB.
- **`docs/arquitectura.md`** (una página: capas, `AppContainer`, flujo de la reproducción y de la restauración, regla de dependencias) y **`docs/bd/modelo-datos.md`** (diagrama `erDiagram` de Mermaid de las tablas de Room y lista de claves de DataStore), escritos desde el código real: el README los enlaza.
- **`docs/release/v1.0.0.md`:** copia de `ai/handoff/release/notas-v1.0.0.md` con los datos finales (B4).
- **`LICENSE`: MIT** (decidido por Brian). Crea `LICENSE` en la raíz con el texto estándar de la licencia MIT y `Copyright (c) 2026 Brian Luis Ruiz Pérez`, y pon «MIT» en la sección «Licencia» del README. Commit `docs: licencia MIT`.
- No subas el APK al repositorio (va en la release).
- Revisa que el repositorio no tenga secretos: `git ls-files` sin `keystore.properties`, `*.jks`, `*.keystore`, `*.p12`, `.env*` ni `local.properties`.
- Commits: `build(release): firma y versión 1.0.0`, `docs: README, capturas y documentos de la versión`.

### B4 · Notas y descripción
- Completa `ai/handoff/release/notas-v1.0.0.md` con la suma SHA-256 del APK y la huella del certificado reales (quita los marcadores `REEMPLAZAR_…`), y copia el resultado a `docs/release/v1.0.0.md`. Pon los mismos datos en la sección «Instalar» del README.
- Deja `ai/handoff/release/github-descripcion-y-etiquetas.md` como está si los datos siguen siendo ciertos.

### B5 · Lo que NO haces
- No mezcles en `main`, no crees etiquetas, no empujes etiquetas ni publiques la release en GitHub. Eso lo hace Brian con los comandos de abajo, después de revisar tu reporte.
- Escribe en el reporte esos comandos listos (ajusta la ruta del APK si cambió):
```bash
git switch main
git merge --ff-only development
git push origin main
git tag -a v1.0.0 -m "Rola 1.0.0"
git push origin v1.0.0
gh release create v1.0.0 app/build/outputs/apk/release/Rola-1.0.0.apk --title "Rola 1.0.0" --notes-file ai/handoff/release/notas-v1.0.0.md
```
y el comando de `gh repo edit` de `github-descripcion-y-etiquetas.md`.

---
## Paso final · Comprobaciones y reporte
- `./gradlew :app:assembleDebug :app:assemblePerfil :app:assembleRelease :app:testDebugUnitTest :app:lintDebug` y todas las pruebas de Compose tras el último cambio.
- `/ponytail:ponytail-review`, `git log` sin autoría de IA, push a `origin development`. Reporte con: resultado de la pasada de la versión firmada (qué se probó y qué no), huella y suma SHA-256, tamaño del APK, comandos para Brian, y estado «esperando revisión».
