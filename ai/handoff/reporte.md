# Reporte · Tarea 10 · Widget

**Estado:** esperando revisión · **Spec:** `specs/009-widget/` · **Grafo leído:** 1.14.1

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

## Ajuste tras la prueba en el Redmi · dos tamaños (grafo 1.14.1)
Brian vio que al achicar el widget se cortaba «Siguiente». Spec actualizada con `/speckit-converge` (Fase 8, T022–T027; FR-001, FR-002, FR-003 y aclaraciones al día). Commits: `242c528 docs(spec)` y `af8ec8f fix(widget)`.
- **Dos tamaños:** completo 4×2 (por defecto) y mediano 4×1. Solo se redimensiona en alto (`resizeMode="vertical"`, `minResizeHeight` 40 dp); el ancho es el de 4 celdas del inicio.
- **Se achica la carátula, nunca los botones:** `widgetLayout(ancho, alto)` con `SizeMode.Exact`. Completo: carátula = ancho − 194 dp, entre 56 y 122 (122 a 360, 86 a 280). Mediano (alto < 130 dp): 60 a 360, 52 a 280, sin logo, título y artista con «…». Botones 48 + 52 + 48 dp en completo, 48 × 3 en mediano (círculo de 44). Contenido centrado en vertical. Pruebas JUnit de las medidas (`WidgetLayoutTest`).
- **Botón principal con el color de la carátula:** reutiliza `coverColors()` del mini reproductor (mismo cálculo, oscuro y claro, ícono con contraste ≥ 4.5:1); sin carátula, lima con ícono oscuro (PEND-08 ampliado).
- **Vista inicial:** carátula de 56 dp para que quepa también en 4×1.

**Prueba en el emulador (`perfil`, Pixel Launcher):**
| Tamaño | Ancho real | Carátula | Resultado |
|---|---|---|---|
| 4×2 | 360 dp | 122 dp | tres botones enteros, centrado (`t10-widget.png`) |
| 4×2 | 281 dp (densidad 746) | 87 dp | «Siguiente» entero dentro de la tarjeta (`t10-widget-280.png`) |
| 4×1 | 360 dp | 60 dp | sin logo, botón con color de la carátula (`t10-widget-mediano-360.png`, claro: `t10-widget-claro.png`) |
| 4×1 | 281 dp | 49 dp (limitada por el alto de 73 dp de la fila) | título «Artist…» cortado, tres botones enteros (`t10-widget-mediano-280.png`) |

**Límites de tamaño (aprobado por Brian; Figma actualizado: 4×1 de 73 dp, carátula 49, anterior/siguiente 48, reproducir 44):** spec al día con `/speckit-converge` (Fase 9, T028–T029). Alto de una a dos filas: `maxResizeHeight="180dp"` en `rola_widget_info.xml`. Con 250 dp el Pixel Launcher dejaba llegar a 3 filas (redondea hacia arriba); con 180 dp se detiene en 2 al arrastrar hasta abajo (`t10-widget-tope-2-filas.png`). El ancho no se redimensiona (`resizeMode="vertical"`, solo asas arriba y abajo): siempre las 4 columnas. En 4×2 el contenido va centrado y la carátula escala con el alto (ya lo hacía `widgetLayout`). Falta ver en el Redmi que el tope también sea de 2 filas (su celda puede medir distinto).

**Una sola fila (pedido de Brian, reemplaza los límites de arriba):** el widget queda solo en 4×1. `rola_widget_info.xml`: `minHeight` 40 dp, `targetCellHeight` 1 y `resizeMode="none"` (spec FR-002 y Fase 10, T030–T031). En el emulador, agregado desde Ajustes, entra como 4×1 (`t10-widget-una-fila.png`). Límite del inicio: un widget que ya estaba en 4×2 conserva su tamaño y no se puede achicar (el Pixel Launcher no muestra asas porque el alto actual supera el máximo); hay que quitarlo y volver a agregarlo. Probé dejar redimensionar en vertical con tope de 60 dp para poder achicarlo, pero tampoco muestra asas, así que lo dejé en `none`. El código de 4×2 en `widgetLayout` queda sin uso salvo en inicios que ignoren el tamaño; no lo borré.

**Vuelta al ajuste vertical (pedido de Brian, reemplaza «una sola fila»):** se revirtió `a341d10`: otra vez 4×2 por defecto, redimensionable solo en vertical de 1 a 2 filas (`maxResizeHeight="180dp"`); el ancho sigue fijo en 4 columnas porque en 3 no caben los tres botones (Brian eligió «solo vertical»). Spec FR-002 y Fase 11 (T032–T033). En el emulador: de 1 fila se estira a 2 y ahí se detiene (`t10-widget-tope-2-filas.png`), y vuelve a 1 fila.

**4×1 por defecto (pedido de Brian: el 4×2 se veía muy vacío):** `minHeight` 40 dp y `targetCellHeight` 1; se sigue pudiendo estirar a 4×2 (spec FR-002, Fase 12, T034). En el emulador el selector ofrece «4 × 1». Un widget ya puesto en 4×2 no cambia solo: se achica con el asa de abajo.

**Tope de 2 filas en dos capas (Redmi dejaba estirar a ~3 filas):** spec FR-002 y Fase 13 (T035–T038).
1. `rola_widget_info.xml`: `maxResizeHeight` 180 dp, `resizeMode="horizontal|vertical"` y `minResizeWidth` 250 dp (no baja de 4 columnas). El 4×1 por defecto no cambia.
2. Si el inicio lo ignora: `altoTarjeta()` limita la tarjeta a `ALTO_MAXIMO` = 230 dp (2 filas del Pixel ≈ 223 dp), alineada arriba; el resto es transparente y sin clic, así que no tapa nada. Prueba JUnit `laTarjetaNoPasaDeDosFilas`.
- Emulador: con un APK de prueba sin `maxResizeHeight` estiré el widget a ~4 filas: la tarjeta se queda arriba con el alto de 2 filas y abajo se ve el fondo (`t10-widget-tope-mas-de-2-filas.png`). Con el APK final se detiene en 2 filas.
- Redmi: el widget de Brian mide 353 × 86 dp (1 fila). No pude estirarlo: HyperOS sigue bloqueando los toques por adb. **Falta que Brian lo estire hacia abajo.** Si en su inicio 2 filas miden más de 230 dp, la tarjeta de 4×2 quedaría con aire abajo y habría que subir `ALTO_MAXIMO` (es un valor fijo, no el de cada inicio).
- Unitarias: 145, 0 fallos. Lint: 0 errores.

**Diferencias con Figma 112:3470 / 112:3549:**
- Botones anterior/siguiente: zona de 48 dp sin hueco entre ellos (Figma: 44 + 4 dp, mismo ancho total en completo). En mediano Figma dibuja 40/36 dp; aquí son 48 por INV-06, así que a 280 dp el título queda más corto que en Figma.
- En el Pixel Launcher la fila de 4×1 mide 73 dp (Figma 84): la carátula queda en 49 dp en lugar de 52.
- La tarjeta de 4×2 del Pixel mide ~223 dp de alto; el contenido va centrado, así que el aire queda repartido arriba y abajo.
- No hay tope de alto: si un inicio deja estirarla a 3 filas, se ve el completo centrado.

## Comprobaciones reales
- `.\gradlew :app:assembleDebug :app:assemblePerfil :app:testDebugUnitTest :app:lintDebug`: **BUILD SUCCESSFUL**. Unitarias: **144, 0 fallos** (con el ajuste). Lint: **0 errores, 17 avisos** (los del widget: `targetCellWidth/Height` solo cuentan desde API 31, se compensa con `minWidth`/`minHeight`; corregí `DisableBaselineAlignment`).
- Compose e instrumentadas (`connectedDebugAndroidTest`, solo emulador): **122 de 122** en el emulador (antes del ajuste de tamaños; el ajuste no toca pruebas instrumentadas) (todas las de `androidTest`), 0 fallos.
- **Prueba manual, emulador (Pixel Launcher, `com.google.android.apps.nexuslauncher`), versión `perfil`:**
  - Agregar desde Ajustes: aparece «Add to home screen»; al aceptar, el widget queda en el inicio. Con widget, la fila dice «Ya está en tu inicio» con palomita y el aviso.
  - Estados: vacío («Elige una canción»), sonando (pausa en el botón, carátula real) y guardada en pausa tras cerrar la app (reproducir en el botón).
  - Botones: anterior, reproducir/pausar y siguiente funcionan con la app abierta y con el proceso detenido (`am stop-app`): el primer toque arranca el servicio, espera a que restaure y suena.
  - Tema: claro y oscuro cambian el widget al momento.
  - Quitar y volver a agregar: funciona; «Ver pasos» abre la hoja.
  - Límite del sistema: tras «Forzar detención», el Pixel Launcher reemplaza el widget por su ícono gris hasta que la app vuelve a abrirse. No es nuestra vista.
- **Redmi (HyperOS, `com.miui.home`), `perfil`:** el widget se agrega y ya carga (lo confirmó Brian tras el arreglo de R8). No pude tocar el inicio por adb: HyperOS bloquea la inyección de toques. Los botones con la app cerrada en el Redmi quedan para Brian.

## Capturas (`ai/handoff/capturas/`)
`t10-widget` (4×2, 360 dp), `t10-widget-280`, `t10-widget-mediano-360`, `t10-widget-mediano-280`, `t10-widget-claro` (4×1 claro), `t10-widget-tope-2-filas`, `t10-widget-una-fila`, `t10-widget-tope-mas-de-2-filas`, `t10-widget-sin-nada` (diseño anterior), `t10-ajustes-widget`, `t10-pasos-widget`.

## Crítica de diseño (SCR-80 y fila de Ajustes)
- **Lo que funciona:** jerarquía clara (carátula → título → botón principal en acento); colores del tema, no de la carátula (PEND-08 A); fila de Ajustes igual a Figma 40:1781; hoja de pasos legible.
- **Diferencias con Figma 41:1906 / 51:5652:**
  1. Alto: Figma dibuja 380×132; el Pixel Launcher da 4×2 celdas (~360×223 dp) y queda aire debajo del contenido. Resuelto después con el ajuste de dos tamaños (ver arriba).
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
1. ~~Aire debajo del contenido en 4×2~~: resuelta con el ajuste de tamaños (contenido centrado).
2. ~~48 dp en anterior/siguiente del mediano~~: aceptado por Brian; Figma actualizado.
