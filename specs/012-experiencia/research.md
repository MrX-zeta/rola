# Investigación: Experiencia y cierre

## 1. Dónde vive «Cambiar letra» (A)
- **Decisión**:
  - `LyricsScreen` recibe `lrclibEnabled` y la condición del botón suma `&& lrclibEnabled`.
  - El valor sale de `LyricsViewModel.lrclibEnabled`, un `StateFlow` que se actualiza solo, así que el botón aparece o desaparece sin cerrar la pantalla.
- **Por qué**: el botón solo existe en SCR-60; la hoja SCR-61 no lo tiene (Figma 38:1690, confirmado con Brian). Si el botón no se dibuja, ya no se puede llegar a `openChange`, y con eso desaparece el aviso «Sin conexión».
- **Alternativa descartada**: atenuar el botón o mostrar un aviso. DEC-11 lo prohíbe.

## 2. Formato de totales (B)
- **Decisión**: `formatTotal(ms): String` en `core/media/Duration.kt`, junto a `formatDuration`.
  - Primero se suman los milisegundos; después se redondea al minuto una sola vez (`(ms + 30 000) / 60 000`), con un mínimo de 1.
  - Devuelve «N min», «N h» o «N h M min».
  - Se borran los textos `minutos` y `menos_de_un_minuto`.
- **Por qué**: «h» y «min» son símbolos de unidad, igual que el «m:ss» que `formatDuration` ya arma en Kotlin. Así la regla es una sola función pura, que se puede probar con JUnit tal como pide la tarea.
- **Alternativa descartada**: tres textos en `strings.xml` y una función que reciba `Resources`. Es más código y no se puede probar con JUnit sin Android.

## 3. Cerrar Cola y Letras deslizando (C)
- **Cómo están hoy**: son capas a pantalla completa dentro de `PlayerSheet`. Aparecen con `AnimatedVisibility` (`entradaCapa`/`salidaCapa`) y no son `ModalBottomSheet`. No tienen gesto de cierre: se cierran con el botón o con Atrás.
- **Decisión**: un solo `Modifier.cerrarDeslizando(reduce, onClose)` que se aplica a la capa entera:
  - **Desde la barra o el asa**: un `draggable` vertical toma lo que ningún hijo consume. Un arrastre en la barra superior o en una zona sin scroll mueve la capa. El asa de la cola consume su propio arrastre, así que tiene prioridad (DEC-24).
  - **Desde el contenido**: un `NestedScrollConnection` recibe en `onPostScroll` el sobrante hacia abajo de la lista cuando ya está arriba. Solo cuenta si la lista no se desplazó en ese gesto; así, un scroll que empezó abajo no cierra la hoja. En `onPreScroll`, si la capa está bajada y el dedo sube, la capa regresa antes de que la lista se desplace.
  - **Al soltar**: decide `swipeCommits` (96 dp o 400 dp/s, DEC-04/DEC-35). Si confirma, se llama `onClose` y la salida ya existente (`salidaCapa`) sigue desde donde quedó. Si no, la capa regresa con `RolaMotion.resorte()`, que ya existe. No hay animación nueva (la tarea 13 es la de movimiento).
  - **Con reducir movimiento**: la capa no se desplaza, igual que `PlayerSheet`; al soltar, se cierra o no se cierra.
- **Alternativa descartada**: convertir las capas en `ModalBottomSheet`. Cambia la entrada, el fondo y el diseño, y se lleva mal con el arrastre de `reorderable`.

## 4. Recientes de Buscar (D)
- **Datos**:
  - `SearchRecentEntity(media_id PK, played_at)`.
  - El DAO registra en una transacción: `INSERT OR REPLACE` y luego recorta a 8 por `played_at DESC`.
  - `remove` y `takeAll` devuelven las filas quitadas para «Deshacer», igual que `HistoryDao.takeAll/restore`.
- **Canciones que ya no existen**:
  - Al mostrar, se cruzan con `songs` con `existing()`, igual que el historial (FR-031). Una canción borrada fuera de la app deja de verse.
  - `PlaylistDao.forgetSong` borra también la reciente cuando la canción la borró la propia app (DEC-08).
- **Teclado**: se quita `LaunchedEffect { foco.requestFocus() }`. La × de «Borrar búsqueda» sigue pidiendo el foco, porque el usuario ya estaba escribiendo.
- **Registro**: en `RolaNavHost`, el `onPlay` de Buscar llama `recents.record(id)` y después `reproducir`. Tocar una reciente hace lo mismo, así que sube al primer lugar.
