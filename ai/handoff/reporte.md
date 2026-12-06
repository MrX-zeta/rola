# Reporte · Tarea 10 · Widget

**Estado:** esperando revisión · **Spec:** `specs/009-widget/` · **Grafo leído:** 1.14.0

## Parte A · Arreglos (Ponytail full)
1. **SCR-61 se cierra mientras busca:** `7ab0b4b fix(lyrics): la hoja se cierra mientras busca`. Sin conexión desde la hoja, se queda en SCR-63 con «Sin conexión» y «Reintentar» a la vista.
2. **`forgetSong` y pruebas:** `f27b72d test(lyrics): pruebas del ViewModel y de borrar canción`. `forgetSong` borra la letra en la misma transacción (`PlaylistDao`). `kotlinx-coroutines-test` 1.10.2 solo como `testImplementation` (aprobada). 5 pruebas nuevas de `LyricsViewModel`; la prueba de Room de borrar canción ahora revisa también la letra.
3. **Todas las Compose (A3):** en la corrida de la Parte A falló solo `resaltadaSeDesplazaALaVistaYSigueSiendoUnInterruptor`, al cerrar la actividad y no en una comprobación; su clase sola pasó completa. Parece inestable en el emulador. La corrida completa del final de la tarea pasó entera (ver Comprobaciones).

## Parte B · Widget
### Pasos B1–B5 (Ponytail off)
Spec Kit completo. Commit `9138d47 docs(spec): 009 widget`. Respuestas de Brian: 1A (tocar abre la app como estaba), 2A («Ya está» con aviso y palomita), 3A (aviso «Confirma en tu inicio» con «Ver pasos»; si el inicio rechaza, la hoja directo), 4A (vacío sin botones, toda la tarjeta abre Rola).

### Paso B6 (Ponytail full)
| Commit | Qué |
|---|---|
| `4c4f4a4` build(deps) | Glance 1.2.0 y la regla de R8 para WorkManager (ver abajo). |
| `75b2be3` feat(widget) | `widgetState()` (sonando, guardada en pausa, vacío, sin permiso) con pruebas; `PlaybackService` publica lo que suena. |
| `5e6d751` feat(widget) | SCR-80 en Glance: tarjeta, carátula con Coil, tres botones que mandan la orden a la sesión de `PlaybackService`, colores del tema, vista inicial propia, se redibuja al cambiar canción, estado o tema. |
| `3c9f832` feat(settings) | Fila «Agregar widget» (APARIENCIA), aviso «Confirma en tu inicio» con «Ver pasos», «Ya está en tu inicio» con palomita y hoja de pasos; pruebas JUnit y Compose. |

**Fallo encontrado en el Redmi y corregido:** con `perfil` el widget se quedaba cargando para siempre, con el indicador de Glance en color dinámico (naranja). Causa: Glance 1.2.0 trae WorkManager 2.7.1, cuya regla de R8 guarda la clase `OverwritingInputMerger` pero no su constructor; R8 lo quita y WorkManager no puede dibujar el widget (`InstantiationException` en el registro). En debug no pasa porque no hay R8. Arreglo: una regla en `app/proguard-rules.pro` (WorkManager 2.10 ya la trae; no agregué la dependencia). Además, la vista inicial ya no es la de Glance: `layout/widget_cargando.xml` dibuja la tarjeta con la paleta (sigue el modo del sistema), el hueco con la marca y dos barras quietas de esqueleto.

## Comprobaciones reales
- `.\gradlew :app:assembleDebug :app:assemblePerfil :app:testDebugUnitTest :app:lintDebug`: **BUILD SUCCESSFUL**. Unitarias: **141, 0 fallos**. Lint: **0 errores, 17 avisos** (los del widget: `targetCellWidth/Height` solo cuentan desde API 31, se compensa con `minWidth`/`minHeight`; corregí `DisableBaselineAlignment`).
- Compose e instrumentadas (`connectedDebugAndroidTest`, solo emulador): **122 de 122** en el emulador (todas las de `androidTest`), 0 fallos.
- **Prueba manual, emulador (Pixel Launcher, `com.google.android.apps.nexuslauncher`), versión `perfil`:**
  - Agregar desde Ajustes: aparece «Add to home screen»; al aceptar, el widget queda en el inicio. Con widget, la fila dice «Ya está en tu inicio» con palomita y el aviso.
  - Estados: vacío («Elige una canción»), sonando (pausa en el botón, carátula real) y guardada en pausa tras cerrar la app (reproducir en el botón).
  - Botones: anterior, reproducir/pausar y siguiente funcionan con la app abierta y con el proceso detenido (`am stop-app`): el primer toque arranca el servicio, espera a que restaure y suena.
  - Tema: claro y oscuro cambian el widget al momento.
  - Quitar y volver a agregar: funciona; «Ver pasos» abre la hoja.
  - Límite del sistema: tras «Forzar detención», el Pixel Launcher reemplaza el widget por su ícono gris hasta que la app vuelve a abrirse. No es nuestra vista.
- **Redmi (HyperOS, `com.miui.home`), `perfil`:** el widget se agrega y ya carga (lo confirmó Brian tras el arreglo de R8). No pude tocar el inicio por adb: HyperOS bloquea la inyección de toques. Los botones con la app cerrada en el Redmi quedan para Brian.

## Capturas (`ai/handoff/capturas/`)
`t10-widget` (oscuro, sonando), `t10-widget-claro`, `t10-widget-sin-nada`, `t10-ajustes-widget`, `t10-pasos-widget`.

## Crítica de diseño (SCR-80 y fila de Ajustes)
- **Lo que funciona:** jerarquía clara (carátula → título → botón principal en acento); colores del tema, no de la carátula (PEND-08 A); fila de Ajustes igual a Figma 40:1781; hoja de pasos legible.
- **Diferencias con Figma 41:1906 / 51:5652:**
  1. Alto: Figma dibuja 380×132; el Pixel Launcher da 4×2 celdas (~360×223 dp) y queda aire debajo del contenido. Se podría centrar mejor o permitir 4×1 en launchers grandes; no lo cambié.
  2. Botones anterior/siguiente en 48 dp (Figma 44) por INV-06.
  3. Texto en la fuente del sistema: Glance no admite fuentes propias (Geist).
  4. En Android 11 las esquinas del widget no recortan (`cornerRadius` solo desde API 31); la carátula sí lleva esquinas en el bitmap.
- **Contraste:** título y artista pasan 4.5:1 en ambos temas. La marca pequeña (acento sobre `surfaceContainer` claro) tiene bajo contraste, pero es decorativa y así está en Figma.
- **Hoja de pasos:** los números «1», «2», «3» no tienen ancho fijo y el texto queda apenas desalineado. Menor.

## Ponytail review (diff de B6)
Sin hallazgos que bloqueen. Uno «nice to have»: al abrir la sesión del widget los datos se calculan dos veces (`datos.first()` y `collectAsState`); ~100 ms, no lo cambié. La regla de R8 no tiene prueba automática; se comprobó a mano con `perfil`.

## Hallazgos de `analyze` (B5)
- **M1 (media):** «Reproducir» con Rola cerrada depende de que Android deje arrancar la música en segundo plano. En el emulador funciona (Android lo permite por venir de un toque en el widget). En el Redmi falta que Brian lo pruebe a mano.
- **L1:** en Android 11 la tarjeta no redondea esquinas (la carátula sí).
- **L2:** fuente del sistema en lugar de Geist.
- **L3:** el selector de widgets muestra el ícono de Rola, no una vista previa de la tarjeta.

## REQUIERE REVISIÓN HUMANA
- `app/proguard-rules.pro` (nuevo) y `proguardFiles(...)` en `release`: configuración de R8. Una sola regla `-keepclassmembers` para el constructor de `InputMerger`.
- `<receiver>` exportado `RolaWidgetReceiver` en el manifiesto: lo exige Android para los widgets; solo acepta `APPWIDGET_UPDATE`.

## Dependencias nuevas
- `androidx.glance:glance-appwidget` 1.2.0 (pedida por la tarea, TEC-GLANCE). Trae WorkManager 2.7.1 (ver el arreglo de R8).
- `kotlinx-coroutines-test` 1.10.2 solo pruebas (aprobada en la tarea 09).

## Para el grafo (propuestas, no editado)
- SCR-80: anotar el límite de «Forzar detención» y la vista inicial propia (`widget_cargando`).
- TEC-GLANCE: anotar la regla de R8 para WorkManager mientras Glance traiga una versión < 2.10.

## Preguntas
1. ¿Aceptamos el aire debajo del contenido en 4×2, o se rediseña la tarjeta para el alto real de dos celdas?
