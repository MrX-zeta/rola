# Tarea 11 · Correcciones finales y Maestro

**Estado:** esperando revisión
**Escrita:** 2026-12-05 · sesión de diseño
**Rama:** `development`. En worktree: actualízalo con `origin/development` antes de empezar y al final sube tu rama a `origin development`.
**Grafo:** 1.15.0 · **Spec Kit:** Partes A y B con spec corta propia (`specs/010-historial/` y `specs/011-reanudar/`); Partes C a E sin spec.
**Ponytail:** off mientras escribes cada spec (`/speckit-specify` a `/speckit-analyze`); full el resto. Detente y pide a Brian que lo cambie en cada vuelta.
**Dispositivo:** emulador; si el Redmi aparece en adb, instálale `perfil` al final.

## Respuestas a la tarea 10
- **`app/proguard-rules.pro` y `<receiver>` exportado:** revisados y **aprobados**. Quedan anotados en el grafo (TEC-GLANCE, SCR-80).
- **Diferencias con Figma:** aceptadas (alto del Pixel, botones de 48 dp, fuente del sistema, esquinas en Android 11, ícono en el selector). El widget queda en 4×1 por defecto con tope de dos filas en dos capas; se aprueba tal como está.
- **`ALTO_MAXIMO` de 230 dp:** es un valor fijo. Si Brian ve que en el Redmi 2 filas miden más, lo sube él con una tarea corta; no lo cambies tú sin que lo pida.
- **Hoja de pasos del widget:** los números «1», «2», «3» sin ancho fijo se arreglan en la Parte D.
- Falta, y es de Brian: estirar el widget hacia abajo en el Redmi y usar los tres botones con Rola cerrada.

## Paso 0 · Comprobación
- `git log --oneline -3` incluye `docs: sesión de diseño tarea 11`. Si no, detente.

---
## Parte A · Borrar historial y tope (DEC-32, función nueva)
### Lectura obligatoria
- Grafo: DEC-32, TBL-HISTORY, DEC-30 (Inicio usa el historial), DEC-09 (todos los avisos se muestran), SCR-70 y SCR-71 (patrón de borrar con «Deshacer»), INV-06.
- Figma: Ajustes SCR-70 oscuro **40:1674** y claro **51:5129**; la fila nueva es **117:3520** (oscuro) y **117:3532** (claro). Usa `figma-design-to-code`.

### Pasos A1 a A5 (Ponytail off)
`/speckit-specify` con este texto:
> En Ajustes › Biblioteca hay una fila «Borrar historial». Al tocarla se borra al instante lo que escuché hace poco y los conteos de reproducciones, y sale un aviso «Historial borrado» con «Deshacer». Si pulso «Deshacer» a tiempo, todo vuelve. Mis favoritas, listas, cola y letras no cambian. El historial guarda como máximo mis últimas 5 000 reproducciones; al pasar de ahí se van borrando las más viejas.

`/speckit-clarify` (propuestas; confirma lo dudoso con Brian):
- Sin diálogo de confirmación: el aviso con «Deshacer» es la red de seguridad (como SCR-71). El aviso dura lo normal de la app (DEC-09); si se agota, no hay vuelta atrás.
- «Deshacer» guarda las filas borradas en memoria solo mientras el aviso está visible; si la app se cierra antes, se pierden.
- Con el historial ya vacío, la fila hace lo mismo y el aviso sale igual.
- Inicio (DEC-30) debe verse bien con el historial vacío: «Escuchado hace poco» muestra su estado vacío existente y los conteos vuelven a cero.
- Sin cambio de esquema en Room si no hace falta; si hace falta una migración, que sea automática (la base está en v3).
- El tope se aplica al registrar una reproducción (borra las más viejas por encima de 5 000), no en un trabajo aparte.

`/speckit-plan`, `/speckit-tasks`, `/speckit-analyze`. Commit `docs(spec): 010 historial`. Detente y pide a Brian que pase Ponytail a **full**.

### Paso A6 · `/speckit-implement` (Ponytail full)
- Pruebas: JUnit/Room del tope (5 001 filas dejan 5 000, quedan las más nuevas), de borrar y de restaurar; Compose de la fila y del aviso con «Deshacer».
- Prueba manual: borrar, deshacer, dejar que se agote el aviso, ver Inicio vacío, volver a escuchar y que se vuelva a llenar.
- `design-critique` de la fila contra Figma (oscuro y claro).

---
## Parte B · Reanudar desde audífonos con la app cerrada (PEND-11, spec corta)
- **Problema:** con la app cerrada (deslizada de recientes), pulsar play en los audífonos, en la notificación o en el widget no restaura la cola; hoy solo se restaura al abrir la app.
- **Qué debe pasar:** el servicio implementa la reanudación de Media3 (`onPlaybackResumption` de `MediaSession.Callback`) con lo guardado por DEC-31: misma cola, canción y minuto exacto, aleatorio, repetir y origen; las canciones borradas del teléfono se omiten. Si no hay nada guardado, no hace nada. Nunca suena sola al abrir la app (DEC-31 sigue igual); solo suena cuando alguien pulsa play.
- `/speckit-specify` corta, `/speckit-plan`, `/speckit-tasks`, `/speckit-analyze` con Ponytail off; commit `docs(spec): 011 reanudar`; Ponytail full para implementar.
- Pruebas: JUnit de la lógica que arma la cola desde lo guardado (con una canción borrada y con nada guardado). Manual en el emulador: `am stop-app`, mandar la tecla de reproducir por adb (`input keyevent KEYCODE_MEDIA_PLAY`) y comprobar que suena donde se quedó. En el Redmi lo prueba Brian con audífonos.
- Revisa que el widget (Tarea 10) siga funcionando con Rola cerrada; usa la misma ruta si ya la tiene y no dupliques código.

---
## Parte C · Maestro (primera vez; Ponytail full)
- Comprueba `maestro --version`. Si no está instalado, **no lo instales por tu cuenta**: anótalo en el reporte, pídele a Brian que lo instale en su equipo y sigue con las demás partes.
- Crea `.maestro/` en la raíz con tres flujos cortos sobre la versión `debug` en el emulador (con música de prueba ya escaneada):
  1. **Recorrido:** abrir la app, pasar por Inicio, Buscar, Biblioteca y Ajustes con la barra inferior y volver.
  2. **Biblioteca oculta no recibe toques** (pendiente desde la revisión 02e): con Biblioteca oculta (estando en Buscar o Ajustes), tocar donde estaría una fila no abre nada.
  3. **Reproducir:** tocar una canción, ver que aparece la mini tarjeta, abrir Reproduciendo, pausar y volver.
- Cada flujo corre solo con `maestro test .maestro/<flujo>.yaml`. Explica en el reporte cómo correrlos y qué datos de prueba necesitan.
- No agregues dependencias al proyecto para esto: Maestro vive fuera de Gradle.

---
## Parte D · Limpieza (Ponytail full)
1. **Avisos de lint (17):** corrige los que sean sencillos y de bajo riesgo; deja un comentario `shortcut:` o explica en el reporte los que no.
2. **Prueba inestable** `resaltadaSeDesplazaALaVistaYSigueSiendoUnInterruptor`: haz que sea estable (esperas explícitas en lugar de pausas fijas) y córrela 3 veces seguidas.
3. **Hoja de pasos del widget:** da ancho fijo a los números «1», «2», «3» para que el texto quede alineado.
4. **Fila «Tema» de Ajustes:** comprueba si al abrir Ajustes se ve un cuadro con el valor equivocado antes de «Oscuro» o «Claro». Si pasa, corrígelo; si no, anótalo.
5. **Nota para el grafo:** cualquier cosa en la app que no coincida con lo que dice el grafo (por ejemplo `repeat_one`, nombres de claves en DataStore) va en el reporte como propuesta; no edites el grafo.
6. **No se incluyen:** PEND-04 (letras incrustadas en el archivo) y PEND-07 (duración mínima al escanear) quedan fuera del primer lanzamiento.

---
## Parte E · Revisión de toda la app
- `/ponytail:ponytail-audit` de todo el repositorio. Es un informe, no cambia código. Pon en el reporte los hallazgos ordenados, cada uno en palabras sencillas; arregla solo lo que sea un error claro y pequeño, y deja lo demás como propuesta.
- Revisa que `app/src/main/AndroidManifest.xml` solo pida los permisos que el grafo permite (lectura de audio, internet para LRCLIB, servicio multimedia en primer plano) y que `allowBackup` siga en `false`.

---
## Paso final · Comprobaciones y reporte
- `./gradlew :app:assembleDebug :app:assemblePerfil :app:testDebugUnitTest :app:lintDebug` y todas las pruebas de Compose tras el último cambio.
- Capturas en `ai/handoff/capturas/`: `t11-ajustes-historial.png` (oscuro y claro), `t11-historial-borrado.png` (el aviso con «Deshacer»), `t11-inicio-vacio.png`.
- `/ponytail:ponytail-review`, `git log` sin autoría de IA, push a `origin development`. Reporte con decisiones, dudas, lo que no se pudo probar y estado «esperando revisión».
