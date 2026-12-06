# Reporte · Tarea 11 · Correcciones finales y Maestro

**Estado:** esperando revisión · **Grafo leído:** 1.15.0 · **Rama:** `development`

## Parte A · Borrar historial y tope (DEC-32)
Spec Kit completo en `specs/010-historial/` (`c74bd93`). Brian confirmó las dudas del clarify («Sí, todas» y «Sí, como SCR-11»). DEC-32 sigue «propuesto» en el grafo; se construyó porque la tarea lo manda.

| Commit | Qué |
|---|---|
| `7a9675c` feat(ajustes) | Fila «Borrar historial» en BIBLIOTECA tras «Carpeta de letras», sin flecha. Borra todo en una transacción y avisa «Historial borrado» con «Deshacer» (vuelve con sus ids y fechas). Si el disco falla: «No se pudo borrar el historial» y no se borra nada; si falla el «Deshacer», no se cierra la app. Tope de 5 000 en la misma transacción que registra cada escucha (las más viejas se van). Sin cambio de esquema. |
| `aa0788f` docs(spec) | Tareas marcadas y capturas. |

- **Pruebas:** Room (borrar no toca favoritas, listas, cola ni letras; «Deshacer» devuelve todo aunque entre tanto se registre otra escucha; 5 001 → 5 000 y se va la más vieja) y Compose (la fila y su toque).
- **A mano en el emulador:** borrar → Inicio como SCR-11; «Deshacer» a tiempo → vuelven «Escuchado hace poco» y «Tu más escuchada»; con el aviso ya cerrado no hay vuelta atrás; una escucha nueva de ≥ 30 s vuelve a aparecer. La música no se detuvo.
- **Figma (T010):** la fila coincide con 117:3520 y 117:3532 (ícono, textos, sin flecha, colores en los dos temas). Comparación a ojo.
- **Capturas:** `t11-ajustes-historial.png`, `t11-ajustes-historial-claro.png`, `t11-historial-borrado.png`, `t11-inicio-vacio.png`.
- **Sin probar:** el tiempo del aviso con un historial real cerca de 5 000 (SC-001); el tope lo cubre la prueba de Room.

## Parte B · Reanudar con la app cerrada (PEND-11)
Spec corta en `specs/011-reanudar/` (`7fb1ef2`). Commit `788fce4 feat(media)`.
- **Causa:** con el proceso muerto Android no tenía a quién entregar el play de los audífonos.
- **Arreglo:** `androidx.media3.session.MediaButtonReceiver` en el manifiesto y `onPlaybackResumption` en `PlaybackService`. Espera la misma restauración de DEC-31 que usa abrir la app y responde con un futuro fallido a propósito: así Media3 solo da play a esa cola (con éxito llamaría a `setMediaItems` y volvería a barajar, perdiendo el orden aleatorio guardado). Media3 escribe un `Log.e` cada vez; es solo un registro.
- **Prueba en el emulador:** pausa en «Agua de mar» a 0:17 con 25 en cola → `am stop-app` (proceso muerto) → `KEYCODE_MEDIA_PLAY` → suena «Agua de mar» desde 0:17 con la misma cola de 25.
- **JUnit:** `PlaybackStoreTest` ya cubría canción borrada, ninguna existente y sin cola; no se añadieron pruebas.
- **Sin probar:** el widget con la app cerrada (desapareció del inicio del emulador al borrarse los datos; su ruta no cambió); play sin nada guardado a mano.
- **REQUIERE REVISIÓN HUMANA · manifiesto:** receptor exportado nuevo (`MediaButtonReceiver`), necesario para recibir el botón de medios.
- **Para Brian en el Redmi:** cerrar Rola desde recientes y pulsar play en los audífonos.

## Parte C · Maestro
`maestro --version`: **no está instalado** (no lo instalé). Commit `c33296d test(maestro)` con tres flujos en `.maestro/`:
- `recorrido.yaml`: Inicio, Buscar, Biblioteca, Ajustes y volver.
- `biblioteca-oculta.yaml`: desde Buscar y Ajustes, tocar donde estarían las filas de Biblioteca no abre el reproductor.
- `reproducir.yaml`: tocar «Agua de mar», ver la mini tarjeta, abrir Reproduciendo, pausar y cerrar.

**Cómo correrlos:** instalar Maestro, abrir el emulador con la versión `debug`, onboarding hecho y la música de prueba escaneada (incluye «Agua de mar» de Ana Vela), y `maestro test .maestro/<flujo>.yaml`. Para `biblioteca-oculta` no debe haber nada sonando. **No se corrieron nunca**: puede hacer falta ajustar algún texto o coordenada la primera vez.

## Parte D · Limpieza
1. **Lint (`1b49c95`):** de 17 avisos quedan 9. Corregidos: `Uri.parse` → `toUri` (2), `mutableLongStateOf` (2), texto `desfase_valor` sin uso, atributos de API 31 del widget marcados como ignorados (Android 11 los descarta sin daño). Quedan, a propósito:
   - 7 de versiones nuevas (AGP 9.5.3, lifecycle 2.11.1, Compose BOM 2026.12.00, Kotlin 2.5.0, coroutines-test 1.11.0): cambiar dependencias no lo pide la tarea.
   - `ExportedService`: `PlaybackService` debe ser exportado para que la notificación, los audífonos y el widget lleguen a la sesión; Media3 revisa quién se conecta.
   - `VectorRaster` en `splash_icono.xml`: el ícono del splash es grande por diseño.
2. **Prueba inestable (`bdae931`):** espera explícita (`waitUntil`) a que la fila LRCLIB llegue a la vista en lugar de mirar en el primer cuadro. Corrida 3 veces seguidas: 3/3 pasaron (una corrida anterior no llegó a correr porque el emulador no tenía espacio para instalar).
3. **Hoja de pasos del widget (`1ab8120`):** los números tienen ancho mínimo de 16 dp (`RolaSpacing.md`); es mínimo y no fijo para que con letra grande crezcan en vez de recortarse.
4. **Fila «Tema» (`eb9b867`):** sí pasaba. Ajustes arrancaba con «Oscuro» por defecto hasta leer la preferencia, así que con «Claro» guardado se veía «Oscuro» un instante. Ahora la fila no muestra valor hasta tenerlo.
5. **Notas para el grafo (propuestas, no editado):**
   - El nodo de DataStore lista `min_duration_s`, que la app no tiene (PEND-07, fuera del primer lanzamiento). Proponer quitarlo o marcarlo pendiente.
   - Las claves de `rola_reproduccion` están en español: `indice`, `minuto_ms`, `aleatorio`, `repetir`, `origen`. El grafo las nombra en prosa; conviene anotarlas tal cual.
   - Repetir tiene tres modos (`OFF`, `ALL`, `ONE`); el grafo no menciona «repetir una».
   - El manifiesto pide `WAKE_LOCK` (ExoPlayer lo usa para no cortar con la pantalla apagada) y `FOREGROUND_SERVICE`; el grafo solo nombra lectura de audio, internet y servicio multimedia. Proponer añadirlos a la lista permitida.

## Parte E · Auditoría y manifiesto
`/ponytail:ponytail-audit` del repositorio (uso supuesto: una persona en su teléfono, hasta ~2 000 canciones).

**Arreglado (error claro y pequeño):**
1. **«Cambiar letra» salía a internet con el interruptor apagado** (`3ead1b7`). Con una letra ya guardada de LRCLIB y el interruptor apagado después, el botón «Cambiar letra» seguía visible y llamaba a LRCLIB. Rompía INV-01. Ahora `alternatives()` revisa el interruptor y no pide nada; la prueba `apagado no llama a la red` cubre también este caso. **REQUIERE REVISIÓN HUMANA · red.**

**Propuestas (no se tocaron):**
2. **`RolaNavHost.kt` tiene 896 líneas** y mezcla navegación, avisos y la lógica de varias acciones (borrar, agregar a la cola, listas). Separar por pantalla haría más fácil probarlo; no hay error hoy.
3. **Con el interruptor apagado, «Cambiar letra» muestra el aviso de sin conexión.** No sale nada a la red, pero el texto no es exacto. Proponer ocultar el botón o un aviso propio.

Lo de red (LRCLIB con límite de tamaño, tiempo de espera y validación), el borrado de archivos (solo con `MediaStore.createDeleteRequest`) y las transacciones de Room se revisaron sin hallazgos.

**Manifiesto:** `allowBackup="false"` sigue igual. Permisos: `READ_MEDIA_AUDIO`, `READ_EXTERNAL_STORAGE` (solo hasta API 32), `INTERNET`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK` y `WAKE_LOCK` (ver nota 5 de la Parte D).

## Comprobaciones finales
- `:app:assembleDebug :app:assemblePerfil :app:testDebugUnitTest :app:lintDebug`: correcto; 145 pruebas unitarias sin fallos; lint con los 9 avisos explicados arriba.
- Todas las pruebas de Compose: **125 de 125** sin fallos. La corrida completa se cortó en la prueba 100 porque el emulador se cayó («System has crashed», con 400 MB libres); las 28 restantes (`SavedLyricsScreenTest`, `SettingsScreenTest`, `RolaNavBarTest`, `SettingsNavigationTest`) pasaron en otra corrida con el emulador abierto desde Android Studio.
- `/ponytail:ponytail-review` en cada parte antes del commit; la de la Parte B se hizo después del commit (sin hallazgos).
- Push a `origin development`: hecho.

## Dudas y pendientes para Brian
- Instalar Maestro y correr los tres flujos.
- El emulador tiene la memoria casi llena (93 %) y se cae en corridas largas. Conviene liberar espacio o ampliarlo.
- En el Redmi: play de audífonos con Rola cerrada; widget con Rola cerrada.
- Las pruebas instrumentadas borran los datos de la app en el emulador (onboarding, historial, widget). No es un error de la app, pero cada corrida obliga a preparar todo de nuevo para las pruebas a mano.
