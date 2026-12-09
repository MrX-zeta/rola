# Tarea 16 · Rotación del teléfono y versión 1.0.2

**Estado:** lista para Claude Code
**Escrita:** 2026-12-09 · sesión de diseño
**Rama:** `development`. En worktree: actualízalo con `origin/development` antes de empezar y al final sube tu rama a `origin development`.
**Grafo:** 1.23.0 (DEC-38; está en `ai/context/` hasta la Parte F, que lo mueve a `docs/`) · **Spec Kit:** `specs/015-rotacion/`
**Ponytail:** off del `/speckit-specify` al `/speckit-analyze`; full el resto. Detente y pide a Brian que lo cambie en cada vuelta.
**Dispositivo:** emulador (rótalo con `adb shell settings put system user_rotation 1` tras `accelerometer_rotation 0`, y `0` para volver a vertical); si el Redmi aparece en adb, instálale `perfil`.
**Skills:** `figma-design-to-code` para leer las pantallas; `design-critique` sobre las capturas horizontales; `review-animations` si tocas animaciones.

## Respuestas a la tarea 15
- **Aprobada.** Se adoptan los valores de Figma (±10°, 0.4) en el grafo. La línea activa de la vista 2 se queda en 24 sp (con 26 se parte); Figma se corrige en la sesión de diseño.
- **Opción `-Prola.firma`:** se queda.
- **Conteos del README:** actualízalos al final de esta tarea con los números reales de las tres suites.

## Paso 0 · Comprobación
- `git log --oneline -3` incluye `docs: sesión de diseño tarea 16`. Si no, detente.
- `git tag` incluye `v1.0.1`. Si no, **detente**: Brian aún no publicó la 1.0.1 y esta sale como 1.0.2 después de ella.

---
## Contexto (ya verificado, no lo redescubras)
- El manifiesto **no** bloquea la orientación ni usa `configChanges`: al girar, `MainActivity` se recrea. Es lo correcto y se mantiene (DEC-38).
- Ya sobreviven con `rememberSaveable`: ruta del NavHost, texto de Buscar, diálogos de lista (crear, borrar, renombrar), hoja de agregar, temporizador, `PlayerSheetState`, pasos del widget, varias hojas.
- Sospechosos de perder estado (`remember` simple): `letraEnPantalla` (RolaNavHost ~824), `eligiendo` y `paraAgregar` (~238–240), `conWidget` (~589), `siguiendo` de LyricsScreen, `orden` de QueueScreen, `abierto` de menús, la página del pager del onboarding, y los `visible` que disparan la cascada. **Verifícalos, no asumas.**
- La reproducción vive en `PlaybackService`; girar no debe pausarla ni reiniciarla ni cambiar de canción.

## Parte A · Auditoría en el emulador (antes de tocar código)
Gira en cada pantalla y estado de la lista y anota qué se pierde o se rompe: onboarding (3 vistas y permiso), Inicio, Biblioteca (las 4 pestañas, scroll, abecedario), álbum, artista, lista, Buscar (con texto y con recientes), Reproduciendo, cola (también arrastrando), letras (siguiendo y no siguiendo), «Cambiar letra», hojas (ordenar, menú de canción, temporizador, agregar a lista), diálogos, Ajustes, Licencias, letras guardadas, widget (la app abierta). Pon la tabla (pantalla → qué pasó) en el reporte.

## Parte B · Que la UI sobreviva (DEC-38)
Spec con este texto:
> Girar el teléfono no pierde nada: la pestaña, la lista abierta, la posición del scroll, las hojas, la cola, las letras, el texto de Buscar, los diálogos y la página del onboarding quedan igual. La música sigue sonando sin cortes ni reinicios. Las animaciones de entrada (cascada de listas, onboarding, barras «sonando») no se repiten al girar. Con «Quitar animaciones» tampoco aparece ninguna.

Criterios: lo que se pierde en la auditoría se arregla con `rememberSaveable` (con `Saver` si hace falta) o subiendo el estado al ViewModel, lo que ya use el código; el arrastre de la cola o del buscador de la barra pueden cancelarse al girar (no es obligatorio conservarlos). Una animación de entrada no se repite si el estado «ya se mostró» se guarda.

## Parte C · Diseño horizontal
1. **Reproduciendo:** carátula cuadrada a la izquierda (alto disponible menos márgenes), título, artista, barra, controles y acciones a la derecha. Cola y letras (capas del `PlayerSheet`) llenan el ancho; el deslizar para cerrar sigue igual.
2. **Barra de navegación y mini tarjeta:** se quedan abajo, más bajas si hace falta; contenido con los márgenes de las barras del sistema y del recorte de pantalla (`WindowInsets`).
3. **Listas, álbumes, Ajustes, Buscar, Inicio:** reutilizan su diseño; cuida que nada quede tapado, que el abecedario siga usable y que las carátulas de Inicio no se estiren.
4. **Onboarding y permiso:** ilustración a un lado y texto + botones al otro, o con scroll si no cabe; los puntos y «Empezar» siempre visibles.
5. **Fuera de alcance:** tabletas, plegables, `NavigationRail`, rediseñar el widget.
No hay Figma horizontal: tú propones el diseño; yo lo reviso con tus capturas y, si hace falta, lo dibujo después en Figma.

## Parte D · Pruebas
- Compose con `ActivityScenario.recreate()` (o `createAndroidComposeRule` + `recreate`) para cada estado que arregles: pestaña, texto de Buscar, hoja abierta, cola, letras, página del onboarding.
- Una prueba de que la reproducción no se reinicia al recrear (mismo `mediaItemIndex` y posición que avanza).
- JUnit para cualquier `Saver` nuevo.
- Capturas en `ai/handoff/capturas/t16-*.png`: Reproduciendo, cola, letras, Biblioteca, Buscar, Ajustes y las 3 vistas del onboarding, en horizontal, oscuro; Reproduciendo y Biblioteca también en claro.
- Corre las tres suites completas (unitarias, Compose, lint); reporta los números.

## Parte E · Versión 1.0.2 (última)
- `versionName` 1.0.2, `versionCode` 3, `Rola-1.0.2.apk`. Comprueba que la huella del certificado sea `c90439e5…a305b1`; si no, **detente**.
- `docs/release/v1.0.2.md` solo con lo nuevo; README: Instalar, Estado y conteos de pruebas.
- Commits: `build(release): versión 1.0.2` y `docs: notas de la versión 1.0.2`. **No** mezcles a `main`, no etiquetes, no publiques: deja los comandos para Brian. Calcula la suma del APK final y no recompiles después.

## Parte F · El repositorio sin rastro del trabajo asistido (al final, después del reporte)
Brian quiere que el repositorio público no muestre el método de trabajo. **El grafo se queda en el repositorio**; lo demás sigue en su disco, pero git deja de rastrearlo. **No borres nada del disco.**
1. Escribe primero el reporte completo y cambia el estado de `siguiente.md`.
2. **Grafo:** `git mv ai/context/knowledge-graph.json docs/knowledge-graph.json`. La sesión de diseño ya lo dejó limpio (versión 1.23.0): no edites su contenido.
3. **Dejan de rastrearse** con `git rm -r --cached`: el resto de `ai/`, `CLAUDE.md`, `.claude/`, `.specify/`, `specs/` y `.githooks/`. Lístalos en `.git/info/exclude` (no en `.gitignore`, que es público y los nombraría) y quita de `.gitignore` las líneas de `.claude/`. Comprueba con `test -e` que todo sigue en el disco y que `git config core.hooksPath` sigue en `.githooks`.
4. **README y `docs/`:** quita la sección «Cómo se construyó» del README y cualquier enlace a lo que dejó de rastrearse. Si un documento enlazaba a `specs/`, apúntalo al grafo o quita el enlace. En el README, la línea del grafo pasa a ser «Decisiones de diseño: `docs/knowledge-graph.json`».
5. **Comprobación:** `git grep -i -n "claude\|ponytail\|spec kit\|speckit\|sesión de diseño\|handoff\|asistid\|\bIA\b"` debe salir vacío (fuera de `docs/knowledge-graph.json` solo puede quedar un falso positivo que expliques en el reporte). Corre `assembleDebug` para confirmar que nada dependía de esos archivos.
6. Commit `chore: documentación del repositorio sin archivos de trabajo locales`, push a `origin development`.
7. PR: `gh pr create --base main --head development --title "Rola 1.0.2: rotación"`, con un cuerpo corto (rotación y versión 1.0.2), **sin** pie «Generated with» ni menciones de herramientas. **No lo fusiones.** En el reporte deja el enlace y los comandos de publicación: `gh pr merge --merge`, `git switch main`, `git pull`, la etiqueta `v1.0.2` sobre `main` y `gh release create`.
8. El historial anterior y las etiquetas `v1.0.0` y `v1.0.1` conservan esos archivos. No lo reescribas.
9. Desde ahora tu `CLAUDE.md` local debe apuntar al grafo en `docs/knowledge-graph.json`: actualízalo (ya no se sube).

## Commits y reporte
Un commit atómico por cambio (`fix(...)`, `feat(player)`, `test(...)`, `docs(spec)`), sin líneas de autoría de IA. Reporte en `ai/handoff/reporte.md` (escríbelo antes de la Parte F) con: tabla de la auditoría, qué se arregló, diseño horizontal (por qué), pruebas y números, APK (tamaño, SHA-256, huella), qué no pudiste probar y los comandos de publicación.
