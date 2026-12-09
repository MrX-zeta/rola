# Revisiones pendientes

Lo que necesita una decisión del dueño o revisión humana. Cuando se resuelva, se marca con la fecha y se refleja en el grafo.

---

## Decisiones del dueño

### R1 · Interruptor de notificaciones (PEND-01) — **resuelta 2026-11-14**: «Otros avisos»; la notificación del reproductor siempre se queda.
- Para seguir sonando con la app cerrada, Android exige que el reproductor muestre su notificación. Si se oculta, la música se detiene al salir.
- **Propuesta:** el interruptor apaga los *otros* avisos (escaneo terminado, letra descargada); la notificación multimedia se queda.
- Bloquea: la tarea de Ajustes. No bloquea la tarea 01.

### R2 · Neutros cálidos (PEND-03) — **resuelta 2026-11-14**: aprobados.
- Grises con un toque cálido (`#10100E`, `#1B1A17`) para alejar la sensación «cripto/Spotify». Comparación en Figma, página «Rola · Kit de marca».
- La tarea 01 ya los usa; si se rechazan, solo cambian los hex en `Color.kt`.

### R3 · Inyección de dependencias (PEND-02) — **propuesta**
- Manual mientras la app sea pequeña; Hilt cuando crezca. Se decide en la tarea 02.

### R4 · Letras dentro del audio (PEND-04), artículos al ordenar (PEND-05), duración mínima al escanear (PEND-07) — **propuestas**
- Ver el grafo. No bloquean nada todavía.

### R5 · Alcance del color de la portada (PEND-08) — **resuelta 2026-11-14**: opción A (solo reproductor, cola, letras y mini reproductor).

## Revisión humana de código
### Tarea 01 (2026-11-14)
- `.claude/settings.json`: atribución vacía y lecturas denegadas de secretos (no cubre `local.properties`).
- `.githooks/commit-msg` y `.gitattributes`: respaldo de INV-07; hay que correr `git config core.hooksPath .githooks` al clonar.
- Spec Kit sin instalar (`uv`, `specify`): bloquea el Paso 2 y PEND-06.
- Íconos temáticos (capa monocroma): verlos en el teléfono; el emulador no los mostró.

**Revisada por la sesión de diseño (2026-11-14):** configuración aprobada. Se agrega `local.properties` a las lecturas denegadas en la tarea 01b. Spec Kit pasa a la 01b. Íconos temáticos: pendiente que Brian los vea en su teléfono.

### Tarea 06 (2026-11-19)
- Fluidez de Biblioteca con 2 000 canciones y 200 álbumes (SC-004): el emulador dibuja por software; falta verla en el Redmi con `perfil`.
- Artistas agrupados por artista del álbum: una canción con invitado no crea su propio artista (reporte, decisión 1).

### Tarea 07 (2026-11-25)
- **Resuelta 2026-11-26:** se desactiva la copia (`allowBackup=false`) en la tarea 08. Antes: `allowBackup` lleva `rola.db` y la cola a otro teléfono, donde los ids del MediaStore son otros (reporte, riesgos).
- Temporizador de sueño: DEC-31 y KV-DATASTORE se contradicen; hoy no se guarda.
- Deslizar la app fuera de recientes y fluidez con 2 000 canciones: verlas en el Redmi.

**Revisada por la sesión de diseño (2026-11-26):** decisiones 1–10 aprobadas; `play_order` aprobado; el temporizador de sueño no se guarda; falta que Brian deslice la tarea en el Redmi y pruebe «Escanear de nuevo» con un archivo nuevo.

### Tarea 08 (2026-11-26)
- **REQUIERE REVISIÓN HUMANA:** copia de seguridad apagada: `allowBackup="false"`, se borró `backup_rules.xml` y `data_extraction_rules.xml` excluye todo en la nube y en el traspaso entre teléfonos (en Android 12+ `allowBackup` solo apaga la nube). Commit `feaa291`.
- Símbolo de Rola en tema claro: la «r» del drawable es blanca fija y casi no se ve sobre el fondo claro (reporte, diferencias en claro).

### Tarea 08 (2026-11-26)
- `allowBackup=false` y reglas de extracción (nube y traspaso): **revisadas y aprobadas por la sesión de diseño**.
- Dos pruebas de `PlaybackStoreTest` fallan en Windows (`preferences_pb.tmp`): se investigan en la tarea 09, Parte A.
- Símbolo de Rola blanco en claro: se arregla en la tarea 09, Parte A.
- Pendiente del dueño: probar `perfil` en el Redmi (fundido del tema, deslizar la tarea, escaneo con archivo nuevo, fluidez con 2 000 canciones).


### Tarea 09 (2026-12-03)
- **REQUIERE REVISIÓN HUMANA · red:** primera vez que la app usa el permiso `INTERNET` (LRCLIB, solo con el interruptor encendido; salen título, artista, álbum y duración, con `User-Agent: Rola/<versión>`). Falta probar una letra real de LRCLIB y la hoja «Cambiar letra» en el Redmi con una canción conocida.
- Aviso «Sin conexión» al buscar en internet desde la hoja SCR-61: probablemente queda detrás de la hoja (se ve bien desde SCR-63). Decidir si la hoja se cierra al buscar o si el aviso va dentro de ella.
- `LyricsViewModel` sin pruebas: necesita `kotlinx-coroutines-test` (dependencia nueva, espera aprobación).
- Diferencias con Figma por decidir: desfase con ícono vs. píldoras con texto, líneas atenuadas por distancia, barra de progreso en claro, ⋮ en la cabecera (reporte, design-critique).
- «Reducir movimiento» en Letras y SCR-62 en vivo: sin probar a mano; probar en el Redmi con `perfil`.

### Tarea 09 (2026-12-03)
- **Red (primera vez que se usa `INTERNET`):** revisada por la sesión de diseño: solo con el interruptor encendido, solo título, artista, álbum y duración, `User-Agent: Rola/<versión>` sin datos personales. **Falta que Brian pruebe en el Redmi** con una canción real y LRCLIB encendido, y abra «Cambiar letra».
- Sin probar a mano: «reducir movimiento» en Letras; SCR-62 en vivo.
- Aviso «Sin conexión» tapado por la hoja de SCR-61: se arregla en la tarea 10, Parte A.
- `forgetSong` sin transacción (puede dejar una letra huérfana): se arregla en la tarea 10, Parte A.

### Tarea 10 (2026-12-05)
- **REQUIERE REVISIÓN HUMANA · configuración de R8:** `app/proguard-rules.pro` nuevo con una regla para WorkManager (sin ella el widget se queda cargando en `perfil`/`release`). Se puede quitar cuando Glance traiga WorkManager ≥ 2.10.
- `<receiver>` exportado del widget (`RolaWidgetReceiver`), como exige Android.
- Falta que Brian pruebe en el Redmi los tres botones del widget con Rola cerrada (HyperOS no deja tocar el inicio por adb).
- Alto del widget en 4×2 (~223 dp) contra 132 dp de Figma: queda aire debajo del contenido. Decidir si se rediseña.

### Tarea 10 (2026-12-05) · revisada
- **Aprobados:** `app/proguard-rules.pro` (regla de WorkManager) y el `<receiver>` exportado del widget.
- **Pendiente de Brian en el Redmi (`perfil`):** estirar el widget hacia abajo (tope de dos filas; si 2 filas miden más de 230 dp, subir `ALTO_MAXIMO`), usar anterior / reproducir / siguiente con Rola cerrada, y confirmar que «Reproducir» arranca la música en segundo plano (M1).
- Pendiente de Brian desde antes: fundido del tema, deslizar la tarea de recientes, «Escanear de nuevo» con un archivo nuevo, fluidez con 2 000 canciones, una letra real de LRCLIB con «Cambiar letra», «reducir movimiento» en Letras.

### Tarea 11 (2026-12-06)
- **REQUIERE REVISIÓN HUMANA · manifiesto:** receptor exportado `androidx.media3.session.MediaButtonReceiver` (reanudar con la app cerrada, PEND-11).
- **REQUIERE REVISIÓN HUMANA · red:** «Cambiar letra» ya no llama a LRCLIB con el interruptor apagado (`3ead1b7`).
- Maestro no está instalado: los tres flujos de `.maestro/` nunca se corrieron.
- Pendiente de Brian en el Redmi: play de audífonos y del widget con Rola cerrada.
- Propuestas al grafo en el reporte (Parte D, nota 5): `min_duration_s`, claves de `rola_reproduccion`, «repetir una», `WAKE_LOCK` y `FOREGROUND_SERVICE`.

### Tarea 11 (2026-12-06) · revisada
- **Aprobados:** receptor exportado `MediaButtonReceiver` (lo exige Media3), `PlaybackService` exportado (aviso de lint explicado), corrección de «Cambiar letra» sin red con el interruptor apagado, DEC-32 y PEND-11.
- **Pendiente de Brian:** instalar Maestro y correr los tres flujos de `.maestro/` (nunca se han corrido); en el Redmi, cerrar Rola desde recientes y pulsar play en los audífonos; widget con Rola cerrada; aviso de «Borrar historial» en el teléfono.
- **Por decidir y arreglar en el cierre:** con el interruptor de LRCLIB apagado, «Cambiar letra» sigue visible y muestra «Sin conexión» (propuesta: ocultarlo). `RolaNavHost.kt` (896 líneas) se queda así hasta después del lanzamiento.
- Emulador casi sin espacio (93 %): se cae en corridas largas.


### Tarea 12 (2026-12-06)
- Sin cambios de red ni de manifiesto. Esquema de Room nuevo (v4, tabla `search_recents`, migración automática que solo agrega la tabla).
- Maestro sigue sin instalar: no se corrieron los flujos ni se agregó `buscar-recientes.yaml`.
- Pendiente de Brian en el Redmi: cerrar la cola y las letras deslizando con el dedo; lo pendiente de la tarea 11.
- Propuestas al grafo en el reporte: DEC-11 → SCR-60; esquema de `search_recents`.

### Tarea 12 (2026-12-06) · revisada
- **Aprobada** sin cambios. «Cambiar letra» queda en Letras (SCR-60).
- **Pendiente de Brian:** instalar Maestro y correr los flujos de `.maestro/` (aún no se corrieron ni existe `buscar-recientes.yaml`); en el Redmi, probar con el dedo cerrar la cola y las letras deslizando hacia abajo, y Buscar sin teclado con «Recientes».
- Sin probar: el gesto de cerrar con TalkBack (se cierra con el botón de la barra).


### Tarea 13 (2026-12-06)
- Sin cambios de red, manifiesto ni base de datos. Recurso nuevo: `ic_repeat_digito.xml`.
- **Pendiente de Brian en el Redmi (`perfil`):** juzgar cada animación de la tabla del reporte (cascada, corazón, vuelta del botón de reproducir ≈ 250 ms, barras, chips, entrar a lista, quitar y «Deshacer»), con y sin «Quitar animaciones», y la fluidez con 2 000 canciones.
- **Por decidir:** escuchar en vivo el cambio de «reducir movimiento» (hoy se aplica al reabrir Rola); activo/inactivo de repetir y aleatorio solo por color.
- Sin revisar: las barras en tema claro (51:2428).
- `RestorePlaybackTest` falló a veces en el emulador lleno (servicio en primer plano fuera de tiempo); pasó al repetirlo. Quedaron audios «Prueba …» en `Music/RolaPrueba` del emulador.
- Propuestas al grafo en el reporte: DEC-28 `repetir_aleatorio` (solo color) y vibración con «reducir movimiento».

### Tarea 13 (2026-12-06) · revisada
- **Aprobada.** Todos los tiempos están en `core/designsystem/Motion.kt`.
- **Pendiente de Brian en el Redmi con `perfil`:** juzgar cascada, cambio de canción en Reproduciendo, reproducir/pausa (el botón tarda ≈ 250 ms en volver), corazón, borrar con «Deshacer», entrar a una lista, repetir y aleatorio, chips, barras (con la música sonando y en pausa) y la fluidez con 2 000 canciones. Probar también con «Quitar animaciones».
- Sin probar: barras en tema claro (51:2428).
- **Decisión de Brian:** si repetir y aleatorio llevan un punto o fondo además del color (hoy solo cambian de color, como Figma).
- `RestorePlaybackTest` falló dos veces en el emulador lleno (servicio en primer plano fuera de tiempo) y luego pasó 4 de 4; si vuelve a fallar con espacio libre, revisarlo.
- Basura en el emulador: audios «Prueba … 1–4» en `Music/RolaPrueba`.


### Tarea 14 (2026-12-06)
- **REQUIERE REVISIÓN HUMANA · release 1.0.0:** revisar el reporte y publicar con los comandos de la sección B5 (mezclar en `main`, etiqueta `v1.0.0`, `gh release create` y `gh repo edit`). No se mezcló, no se etiquetó ni se publicó nada.
- **Pendiente de Brian en el Redmi:** no estaba conectado a adb. Instalar `Rola-1.0.0.apk` (desinstalar antes las versiones de prueba: cambia la firma y se pierden sus datos) y repetir la pasada corta: widget y play de los audífonos con la app cerrada. Sentir el deslizar de la carátula y de la mini tarjeta (a los dos lados, dos veces seguidas y con «Quitar animaciones»).
- **Pendiente de Brian:** instalar Maestro y correr los 3 flujos de `.maestro/` (no se corrieron: Maestro no está en esta máquina).
- **Por decidir:** la línea «Pendiente» de «Estado» en el README se quitó porque no había nada que listar; agregarla si hace falta.
- Sin probar: el widget en 4×2 (la captura del README es 4×1); la búsqueda en LRCLIB con resultado (las canciones de prueba son inventadas; la red respondió «sin letra»).
- `RestorePlaybackTest` volvió a tumbar la corrida con el emulador saturado (94 %, dibujo por software). Tras reiniciar el emulador pasaron las 150. Si vuelve a fallar con el emulador sano, revisarlo como error propio.

### Tarea 14 (2026-12-06) · revisada
- **Aprobada.** El APK `Rola-1.0.0.apk` está firmado, no es depurable y su suma SHA-256 coincide con la del README.
- **Pendiente de Brian antes de publicar:** instalar el APK firmado en el Redmi (desinstalar antes las versiones de prueba) y probar widget, audífonos con la app cerrada, el deslizar de la carátula y de la mini tarjeta (a los dos lados, dos veces seguidas, con «Quitar animaciones»); instalar Maestro y correr los tres flujos.
- **No recompilar `release` antes de publicar:** cada compilación da otra suma. Si se recompila, recalcular la suma en `README.md`, `docs/release/v1.0.0.md` y `ai/handoff/release/notas-v1.0.0.md`.
- **Para la tarea 15:** prueba propia de la mini tarjeta para el arreglo del deslizar; mensaje claro si a `keystore.properties` le falta una clave.


### Tarea 15 (2026-12-06)
- **REQUIERE REVISIÓN HUMANA · release 1.0.1:** publicar con los comandos del reporte (mezclar en `main`, etiqueta `v1.0.1`, `gh release create`). **No recompilar `release` antes**: la suma del README es la del APK actual.
- **Pendiente de Brian:** `/review-animations` sobre las tres vistas del onboarding y sentirlas en el Redmi con `perfil`.
- **Para la sesión de diseño:** DEC-28 `onboarding_animado` con los valores de Figma (±10°, opacidad lejana 0.4); diferencias previas con Figma en la vista 2 (línea activa 24 sp contra 26; «una vez más» en claro) y el borde del interruptor en claro.
- Los conteos de pruebas del README no incluyen las nuevas de esta tarea.


### Revisión de la tarea 15 (sesión de diseño, 2026-12-09)
- **Aprobada.** Pruebas de las animaciones y de reducir movimiento, versión 1.0.1 con la misma huella de certificado que la 1.0.0. La v1.0.0 ya está publicada.
- **Pendiente de Brian:** publicar la 1.0.1 (o esperar a la 1.0.2 de la tarea 16 y publicar solo esa); `/review-animations` sobre el onboarding.
- **Figma:** bajar la línea activa de la vista 2 a 24 sp (la app es la correcta). Los otros dos detalles claros son menores.
- Los conteos de pruebas del README se actualizan en la tarea 16.


### Tarea 16 (2026-12-09)
- **REQUIERE REVISIÓN HUMANA · release 1.0.2:**
  - Revisar el PR `development → main` y publicar con los comandos del reporte.
  - **No recompilar `release` antes**: la suma del README es la del APK actual.
- **REQUIERE REVISIÓN HUMANA · diseño horizontal:** es una propuesta sin Figma. Revisar las capturas `t16-*` y decidir:
  - si Biblioteca, Buscar y Ajustes necesitan más filas en horizontal;
  - si álbum y artista ponen la carátula al lado.
- **Pendiente de Brian:** probar la 1.0.2 en el Redmi, que no estaba conectado. Incluye girar, letra grande en horizontal y «Cambiar letra» al girar.
