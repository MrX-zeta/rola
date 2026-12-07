# Reporte · Tarea 14 · Arreglo del deslizar y primera release

**Estado:** esperando revisión · **Rama:** `development`

| Commit | Parte | Qué |
|---|---|---|
| `9f7834a` docs(spec) | A | `/speckit-converge` en `specs/013-movimiento/`: tareas T037–T040 del error del deslizar. |
| `a2987f8` fix(player) | A | La carátula que sale al deslizar no reaparece en el centro, en Reproduciendo y en la mini tarjeta. |
| `b580a7d` build(release) | B1 | Firma de `release` desde `keystore.properties` (solo si existe) y versión 1.0.0 (`versionCode` 1). |
| `61f02f6` docs | B3 | Licencia MIT. |
| `251c6f9` docs | B3/B4 | README, imágenes de `docs/readme/`, `docs/arquitectura.md`, `docs/bd/modelo-datos.md` y `docs/release/v1.0.0.md`. |
| `7ef0f1a` docs | B3 | El README decía que el primer arranque «escanea»; solo lee el MediaStore. |
| `a41533b` docs(release) | B4 | Suma SHA-256 del APK final (ver «APK»). |

## Parte A · Deslizar la carátula
- **Causa (confirmada):** al llegar al umbral se llamaba a «siguiente» y el desplazamiento volvía a 0 de inmediato. Durante el fundido cruzado de 350 ms, la carátula vieja se seguía dibujando, ya en el centro.
- **Arreglo:** función común `entrarTrasDeslizar` (`Swipe.kt`), usada por Reproduciendo y la mini tarjeta:
  - al confirmar, la carátula queda invisible;
  - cambia la canción y espera a que el servicio la avise (máximo 500 ms);
  - vuelve el desplazamiento a 0 y la nueva entra con el fundido de siempre (350 ms; 100 ms con «reducir movimiento»).
  - En Reproduciendo, mientras dura ese paso no se usa el fundido cruzado, para que la vieja no aparezca mezclada.
- Si no llega al umbral, regresa con el resorte como antes. Título, artista y colores no cambiaron.
- **Prueba Compose nueva** en `NowPlayingTest`, con el reloj de pruebas: tras confirmar el deslizamiento, en ningún cuadro la carátula saliente se dibuja cerca del centro (a los dos lados, y con «reducir movimiento»).
- **Capturas:** `t14-deslizar-antes.png` (la vieja de vuelta en el centro) y `t14-deslizar-despues.png` (cuadros del emulador).

## Parte B · Release 1.0.0
### APK
- **Archivo:** `app/build/outputs/apk/release/Rola-1.0.0.apk` (copia de `app-release.apk`; AGP no renombra fácil, así que se copia).
- **Tamaño:** 11 340 074 bytes (≈ 10.8 MiB).
- **SHA-256:** `4bc9bc76e9c6515f7bd55d53b3b47d67ee46a317f4dff6ec37df23cca210af30`
- **Huella del certificado (SHA-256):** `c90439e5fc8e22039d5e27d39edf5c7f354e13392729fb41e3bf3a8730a305b1`. Distinta de la de depuración.
- Firma v2, **no depurable**, `minSdk` 30, `targetSdk` 37, `versionName` 1.0.0.
- **Ojo: la compilación no es reproducible byte por byte.** La primera compilación dio otra suma (`1c0d8be5…`); la del paso final, esta. Ya actualicé README y notas. **Si vuelves a correr `assembleRelease` antes de publicar, recalcula la suma** (`Get-FileHash`) y cámbiala en `README.md`, `ai/handoff/release/notas-v1.0.0.md` y `docs/release/v1.0.0.md`. La huella no cambia.
- **R8:** compiló sin reglas nuevas. El widget (regla de WorkManager) y las letras funcionan en la versión firmada. El cliente de LRCLIB solo usa `HttpURLConnection` y `org.json`, que R8 no quita.
- `keystore.properties` solo se comprobó con `Test-Path`; no se leyó.

### Pasada en el emulador con la versión firmada
La pasada se hizo con la primera compilación (mismo código; solo cambió la suma).
- **Funciona:** bienvenida y permiso de audio, lectura de la música (35 canciones), reproducir, Reproduciendo, favoritas, cola, crear la lista «Viaje» y agregarle una canción, Buscar con recientes, letras con LRCLIB apagado («Apagado») y encendido («Buscar en internet» → sin letra: las canciones de prueba son inventadas), «Borrar historial» → «Deshacer», widget con sus tres botones (pausa, siguiente, anterior), tema claro y oscuro, versión «Rola 1.0.0» en Ajustes.
- **Reanudar con la app cerrada:** tras `am stop-app`, `KEYCODE_MEDIA_PLAY` retomó la misma canción.
- **No probado:** el widget 4×2 (solo 4×1), una búsqueda en LRCLIB que sí encuentre letra, Maestro (no está instalado) y el Redmi (no apareció en adb).
- El emulador dibuja por software (≈ 1 cuadro por segundo) y está al 94 %: algunos toques se perdieron y se repitieron. No fue la app.

### Documentos
- **README:** sigue el orden y el tono del borrador; todos los `[[…]]` se llenaron con datos del código (carpetas reales, AGP 9.5 / Gradle 9.6, 154 pruebas unitarias y 150 instrumentadas, 3 flujos de Maestro, fuentes con OFL 1.1).
- Correcciones al borrador: el diagrama de letras consulta LRCLIB solo cuando el usuario lo pide; los enlaces legales apuntan a las pantallas de la app (`docs/legal/` solo tiene `licencias/`); se quitó la línea «Pendiente» de «Estado» porque no había nada que poner.
- Imágenes en `docs/readme/`: portada (1626×708), cinco pantallas (540×1170, ≤ 150 KB cada una) y el widget 4×1.

## Pruebas (paso final)
- `assembleDebug`, `assemblePerfil`, `assembleRelease`: correctos.
- **Unitarias:** 154, sin fallos.
- **Lint:** 0 errores, 11 avisos (versiones nuevas de dependencias y el servicio de medios exportado, que Media3 necesita).
- **Compose en el emulador:** **150 de 150**, en una sola corrida (18 min) tras reiniciar el emulador. Antes, con el emulador saturado, dos corridas se cayeron: `RestorePlaybackTest` (servicio en primer plano fuera de tiempo) y fallos de `PixelCopy`. El logcat mostraba al sistema atascado, no errores de la app. Incluye las 3 pruebas nuevas del deslizar.

## Cierre
- `/ponytail:ponytail-review` sobre `9f7834a..HEAD`. Dos hallazgos «debería arreglarse», **no corregidos** (no son errores y la tarea no los pide):
  1. La mini tarjeta no tiene una prueba propia del arreglo; usa la misma función que Reproduciendo, que sí está probada.
  2. Si `keystore.properties` existe pero le falta una clave, Gradle falla con un error poco claro en vez de decir qué clave falta.
- `git log` revisado: sin líneas de autoría de IA. Push a `origin development`.

## Comandos para Brian (B5; no ejecutados)
```bash
git switch main
git merge --ff-only development
git push origin main
git tag -a v1.0.0 -m "Rola 1.0.0"
git push origin v1.0.0
gh release create v1.0.0 app/build/outputs/apk/release/Rola-1.0.0.apk --title "Rola 1.0.0" --notes-file ai/handoff/release/notas-v1.0.0.md
gh repo edit --description "Reproductor de música local para Android: biblioteca, listas, letras sincronizadas (.lrc o LRCLIB), widget y gestos. Sin cuentas ni anuncios, sin conexión primero. Kotlin + Jetpack Compose + Media3." --add-topic android,android-app,kotlin,jetpack-compose,material-design-3,media3,exoplayer,music-player,offline-first,synced-lyrics,lrclib,glance,room-database
```

## Dudas y pendientes para Brian
- **REQUIERE REVISIÓN HUMANA:** revisar y publicar con los comandos de arriba.
- **En el Redmi:** desinstalar las versiones de prueba (cambia la firma; se pierden sus datos), instalar `Rola-1.0.0.apk` y probar el widget y el play de los audífonos con la app cerrada. Sentir el deslizar de la carátula y de la mini tarjeta: a los dos lados, dos veces seguidas y con «Quitar animaciones».
- **Maestro:** instalarlo y correr los 3 flujos de `.maestro/`.
- **«Estado» en el README:** ¿agregar una línea de pendientes?
- **Ponytail 1 y 2:** ¿se hacen en una tarea aparte?
