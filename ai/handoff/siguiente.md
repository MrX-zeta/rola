# Tarea 10 · Widget

**Estado:** esperando revisión
**Escrita:** 2026-12-03 · sesión de diseño
**Rama:** `development`. En worktree: actualízalo con `origin/development` antes de empezar y al final sube tu rama a `origin development`.
**Grafo:** 1.14.0 · **Spec Kit:** Parte A, arreglos pequeños (sin spec nueva); Parte B, función nueva en `specs/009-widget/`.
**Ponytail:** full en la Parte A; off del Paso B1 al B5; full desde el Paso B6.
**Dispositivo:** emulador; si el Redmi aparece en adb, instálale `perfil` al final (el widget **debe** probarse en el Redmi: su launcher es el de HyperOS).

## Respuestas a la tarea 09
- **Red/`INTERNET`:** revisada y **aprobada**.
- **Aviso «Sin conexión» tapado por la hoja de SCR-61:** la hoja **se cierra mientras busca** (como al elegir carpeta). El aviso y el resultado se ven en Letras o SCR-63. Va en la Parte A.
- **`kotlinx-coroutines-test`** (solo `testImplementation`): **aprobada**. Pruebas de `LyricsViewModel` y de `forgetSong`; `forgetSong` pasa a **una sola transacción** (sin letra huérfana).
- **Diferencias 1–6:** aceptadas como están en la app (desfase con botones de ícono de 48 dp, líneas atenuadas por distancia, barra de progreso en claro, «Cambiar letra» solo con LRCLIB y duración distinta, sin ⋮, fondo con `CoverColors`). Los textos «Con LRCLIB, letras de la comunidad.» y «Busca un archivo .lrc en SnapTube Audio, Music o Download.» **quedan**. Figma ya no dibuja ⋮ ni el ícono central de letras en Reproduciendo.
- Falta, y es de Brian: probar en el Redmi una canción real con LRCLIB encendido y abrir «Cambiar letra».

## Paso 0 · Comprobación
- `git log --oneline -3` incluye `docs: sesión de diseño tarea 10`. Si no, detente.

---
## Parte A · Arreglos (Ponytail full)
1. **SCR-61:** al pulsar «En internet» la hoja se cierra mientras busca; el aviso «Sin conexión» con «Reintentar» se ve. Commit `fix(lyrics): la hoja se cierra mientras busca`.
2. **`forgetSong` en una transacción** y pruebas de `LyricsViewModel` y de `forgetSong` (agrega `kotlinx-coroutines-test` solo para pruebas). Commit `test(lyrics): pruebas del ViewModel y de borrar canción`.
3. **Vuelve a correr todas las pruebas de Compose** (`connectedAndroidTest`) completas tras el último arreglo de la tarea 09 y anota el resultado.

---
## Parte B · Widget
### Lectura obligatoria
- Grafo: DEC-14 (Widget), DEC-15 (tema), DEC-13 (Ajustes), DEC-31 (reproducción guardada), INV-06, INV-11 (seguir sonando con la app cerrada), TEC-GLANCE si existe, SCR-80.
- Pantallas: SCR-80 Widget 41:1888 / claro 51:5648; SCR-70 Ajustes (fila «Agregar widget — Ponlo en tu pantalla de inicio», en APARIENCIA) 40:1674 / 51:5129. Usa `figma-design-to-code`. Figma muestra el widget sobre la pantalla de bloqueo/inicio: es solo contexto; **lo que se construye es la tarjeta** (carátula de 100 dp con esquinas redondeadas, título y artista, anterior / reproducir-pausa / siguiente, símbolo de Rola pequeño arriba a la derecha).
### Paso B1 · `/speckit-specify`
> Puedo poner un widget de Rola en mi pantalla de inicio: veo la carátula, el título y el artista de lo que suena (o de lo último que escuché), y con él pauso, reproduzco, paso a la siguiente o regreso a la anterior sin abrir la app. Tocar la carátula o el título abre Rola. En Ajustes, «Agregar widget» me ayuda a ponerlo; si ya lo tengo, me lo dice.
### Paso B2 · `/speckit-clarify` (propuestas; confirma lo dudoso con Brian)
- **Tamaño:** 4×2 celdas por defecto, redimensionable a lo ancho (mínimo 3×2); en Figma la tarjeta es horizontal.
- **Estados:** (1) suena o en pausa con canción actual; (2) nada reproducido todavía pero hay reproducción guardada (DEC-31): muestra la última canción y el botón reproducir la reanuda donde se quedó; (3) sin nada: «Elige una canción» y tocar abre Rola. Los controles no reaccionan con la app sin permiso de audio; en ese caso tocar abre Rola.
- **Tema:** sigue el tema elegido en Ajustes (sistema/oscuro/claro); color de la tarjeta de `surfaceContainer`, botón principal con `accent`/`onAccent` (como Figma); **no** toma el color de la carátula (PEND-08 opción A).
- **Actualización:** al cambiar la canción o el estado de reproducción, no por reloj. Sin barra de progreso. Carátula pedida al tamaño real y con respaldo si no hay.
- **«Agregar widget»** (DEC-14): `requestPinAppWidget`; si ya hay uno (`getAppWidgetIds`), el botón dice «Ya está en tu inicio» y no pide otro; si el launcher no lo admite (o no responde, como puede pasar en HyperOS), una hoja con los pasos: mantén pulsado el inicio → Widgets → Rola. Muestra aviso al pedirlo.
- **Accesibilidad:** cada botón con descripción («Anterior», «Reproducir», «Pausar», «Siguiente»), objetivo ≥ 48 dp (INV-06), tarjeta con descripción de la canción.
### Paso B3 · `/speckit-plan`
- `feature/widget` con **Glance** (`glance-appwidget`; ya figura en Licencias). Receptor del widget y metadatos en el manifiesto; el widget no mantiene un reproductor propio: manda los comandos a la sesión multimedia existente.
- Fila nueva en `feature/settings` (APARIENCIA).
- Movimiento: ninguno propio; el widget no anima. La hoja de pasos usa la animación de hojas de siempre.
### Paso B4–B5 · `/speckit-tasks` y `/speckit-analyze`
- Commit `docs(spec): 009 widget`. Detente y pide a Brian que pase Ponytail a **full**.
### Paso B6 · `/speckit-implement`
- Pruebas: JUnit de la lógica de estado del widget (qué se muestra en cada caso, texto de la fila de Ajustes con y sin widget); Compose de la fila de Ajustes y de la hoja de pasos. El widget en sí se prueba a mano.
- Prueba manual en el emulador y, si hay Redmi, ahí: agregar desde Ajustes, ver los tres estados, usar los tres botones con la app cerrada, cambiar de tema, quitar y volver a agregar. Anota qué launcher usó.
- `design-critique` de SCR-80 (oscuro y claro) y de la fila nueva de Ajustes.

---
## Paso final · Comprobaciones y reporte
- `./gradlew :app:assembleDebug :app:assemblePerfil :app:testDebugUnitTest :app:lintDebug` y todas las de Compose tras el último cambio.
- Capturas: `t10-widget.png`, `t10-widget-claro.png`, `t10-widget-sin-nada.png`, `t10-ajustes-widget.png`, `t10-pasos-widget.png`.
- `/ponytail:ponytail-review`, `git log` sin autoría de IA, push a `origin development`. Reporte y estado «esperando revisión».
