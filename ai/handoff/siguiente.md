# Tarea 12 · Experiencia y cierre

**Estado:** esperando revisión
**Escrita:** 2026-12-06 · sesión de diseño
**Rama:** `development`. En worktree: actualízalo con `origin/development` antes de empezar y al final sube tu rama a `origin development`.
**Grafo:** 1.17.0 · **Spec Kit:** una sola spec `specs/012-experiencia/` para las Partes A a D (cuatro mejoras de uso); la Parte E (Maestro) y la F no llevan spec.
**Ponytail:** off del `/speckit-specify` al `/speckit-analyze`; full el resto. Detente y pide a Brian que lo cambie en cada vuelta.
**Dispositivo:** emulador; si el Redmi aparece en adb, instálale `perfil` al final.
**Después de esta viene la tarea 13 (movimiento):** aquí no se animan cosas nuevas. Si una mejora necesita movimiento, déjala sin animar y anótalo en el reporte.

## Respuestas a la tarea 11
- **`MediaButtonReceiver` exportado, `PlaybackService` exportado y el arreglo de «Cambiar letra» sin red:** revisados y **aprobados**.
- **Dudas del clarify de DEC-32:** confirmadas por Brian. DEC-32 y PEND-11 ya están como «decidido» y «resuelto» en el grafo.
- **`RolaNavHost.kt` (896 líneas):** se queda así hasta después del lanzamiento. No lo separes en esta tarea.
- **Notas para el grafo (DataStore, repetir, permisos):** ya aplicadas en 1.16.0.
- Falta, y es de Brian: instalar Maestro y las pruebas en el Redmi (ver `revisiones-pendientes.md`).

## Paso 0 · Comprobación
- `git log --oneline -3` incluye `docs: sesión de diseño tarea 12`. Si no, detente.

---
## Lectura obligatoria
- Grafo: DEC-11 (nota del 2026-12-06), DEC-33, TBL-SEARCH-RECENTS, DEC-34, DEC-35, DEC-30 (tocar una canción arma la cola), DEC-24 (arrastre de la cola), DEC-04 (umbrales de gesto), DEC-09, INV-06, INV-10.
- Figma (archivo `SgqjjZGWGQKXuJVtv5VmNf`, usa `figma-design-to-code`): **Buscar · recientes** oscuro **123:3520** y claro **123:3618**; Buscar con resultados 35:1288 / 51:4081; Opciones de letra SCR-61 38:1690 / 51:4894; Cola SCR-52 36:1557 / 51:4570; Letras SCR-60 38:1574 / 51:4780; Lista con canciones SCR-32 34:1345 / 51:3943.

---
## Pasos 1 a 5 · Spec (Ponytail off)
`/speckit-specify` con este texto:
> 1) Si el interruptor «Buscar letras en internet» está apagado, la opción «Cambiar letra» desaparece de las opciones de letra; al encenderlo vuelve. 2) Los tiempos totales de una lista, álbum o artista se muestran en horas y minutos: «19 h 34 min» en lugar de «1174 min»; con menos de una hora solo «32 min»; con horas exactas solo «2 h». 3) Las hojas de la cola y de las letras se cierran deslizando hacia abajo. 4) En Buscar el teclado no se abre solo; sale al tocar el campo. Con el campo vacío veo «Recientes»: las últimas canciones que reproduje desde Buscar, con un × para quitar cada una y «Borrar» para quitarlas todas, con aviso y «Deshacer».

`/speckit-clarify` (propuestas; confirma lo dudoso con Brian):
- **A.** Con el interruptor apagado, «Cambiar letra» **no se dibuja** (no queda atenuado ni con aviso). Lo que ya está guardado se sigue mostrando. Si el interruptor se enciende con la hoja abierta, aparece sin cerrarla.
- **B.** Reglas de DEC-34: suma en segundos y redondea una sola vez al minuto; menos de 1 min muestra «1 min». Se aplica a **todo** total de duración de la app (revisa lista, álbum, artista, Favoritas, Inicio). La duración de una canción sigue en m:ss. Se centraliza en una función con pruebas.
- **C.** Reglas de DEC-35: cerrar desde la barra superior o el asa siempre; desde el contenido solo con la lista arriba del todo; umbral 96 dp o 400 dp/s; sigue al dedo y nunca queda a medias. En la cola, arrastrar una fila para reordenar tiene prioridad (DEC-24). Revisa **cómo está hecha hoy** cada hoja (`ModalBottomSheet`, pantalla propia u otra) y dilo en la spec. Si una ya cierra deslizando, solo se comprueba y se prueba.
- **D.** Reglas de DEC-33: sin enfoque automático (sin teclado al entrar); últimas 8 canciones reproducidas desde resultados de Buscar; sin repetidas (si se repite, sube); tabla nueva `search_recents` (`media_id`, `played_at`) en Room **v4 con migración automática**; una canción borrada del teléfono sale de recientes; sin recientes no se muestra la sección ni texto de vacío; × y «Borrar» con aviso y «Deshacer» (mismo patrón de DEC-32); tocar una reciente reproduce igual que un resultado (DEC-30). Al escribir, los recientes dan paso a los resultados. **No se guardan textos de búsqueda.**
- Duda para Brian: si prefiere que el teclado se abra solo con un retraso de 600 ms en lugar de no abrirse, se cambia; la propuesta es que no se abra.

`/speckit-plan`, `/speckit-tasks`, `/speckit-analyze`. Commit `docs(spec): 012 experiencia`. Detente y pide a Brian que pase Ponytail a **full**.

---
## Paso 6 · `/speckit-implement` (Ponytail full)
Un commit por parte, en este orden:
1. **A · «Cambiar letra» oculto** (`fix(lyrics)`). Pruebas: JUnit/Compose de que no se dibuja con el interruptor apagado y sí con él encendido. Corrige también el aviso «Sin conexión» que salía en ese caso.
2. **B · Duración en horas** (`feat(core)`). Pruebas JUnit de la función: 0 s, 59 s, 60 s, 32 min, 59 min 40 s, 1 h exacta, 120 min, 1174 min → «19 h 34 min», 1 min 29 s sumados de canciones que redondeadas por separado darían otro total.
3. **C · Cerrar hojas deslizando** (`feat(player)`). Pruebas Compose si es posible; si no, prueba manual con capturas. Comprueba que arrastrar una fila de la cola no cierre la hoja y que el scroll de la lista de letras no cierre la hoja cuando no está arriba.
4. **D · Buscar con recientes** (`feat(search)`). Pruebas: Room (máximo 8, sin repetidas y la repetida sube, borrar una canción del teléfono la quita, «Deshacer» devuelve), migración v3→v4, Compose (sin teclado al entrar, aparecen y desaparecen los recientes al escribir). Compara con Figma 123:3520 / 123:3618.

`design-critique` de Buscar con recientes (oscuro y claro) contra Figma.

---
## Parte E · Maestro (Ponytail full)
- `maestro --version`. Si **no** está instalado, no lo instales por tu cuenta: anótalo en el reporte y sigue. Si **sí** está:
  1. Corre los tres flujos de `.maestro/` en el emulador (`debug`, onboarding hecho, música de prueba escaneada) y arregla textos o coordenadas de los que fallen. Anota cuáles pasaron.
  2. Agrega `.maestro/buscar-recientes.yaml`: entrar a Buscar (no sale teclado), buscar «mar», tocar una canción, volver a Buscar con el campo vacío y ver «Recientes» con esa canción, quitarla con × y «Deshacer».
- Los flujos viven fuera de Gradle; no agregues dependencias.

---
## Parte F · Hallazgos de Brian en el Redmi
- Lee `ai/handoff/revisiones-pendientes.md`: si Brian anotó resultados nuevos en «Tarea 11», arréglalos si son errores claros y pequeños; lo demás va al reporte como propuesta. Si no anotó nada, sáltala.

---
## Paso final · Comprobaciones y reporte
- `./gradlew :app:assembleDebug :app:assemblePerfil :app:testDebugUnitTest :app:lintDebug` y todas las pruebas de Compose tras el último cambio (si el emulador se cae por falta de espacio, dilo y córrelas por partes).
- Capturas en `ai/handoff/capturas/`: `t12-buscar-recientes.png` (oscuro y claro), `t12-buscar-sin-teclado.png`, `t12-lista-horas.png`, `t12-cola-cerrar.png`, `t12-letras-cerrar.png`, `t12-letra-sin-cambiar.png`.
- `/ponytail:ponytail-review`, `git log` sin autoría de IA, push a `origin development`. Reporte con decisiones, dudas, lo que no se pudo probar y estado «esperando revisión».
