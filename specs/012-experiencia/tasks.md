# Tareas: Experiencia y cierre

Rutas: `java/` = `app/src/main/java/com/luis/rola/`, `test/` = `app/src/test/java/com/luis/rola/`, `androidTest/` = `app/src/androidTest/java/com/luis/rola/`.
Un commit por fase, en orden A → B → C → D (tarea 12, paso 6).

## Phase 1: Historia 1 · «Cambiar letra» oculto (P1) · `fix(lyrics)`
- [ ] T001 [US1] `java/feature/lyrics/LyricsScreen.kt`:
  - Añadir el parámetro `lrclibEnabled: Boolean`.
  - Dibujar el botón solo con `lrclibEnabled` encendido (FR-001, FR-002).
- [ ] T002 [US1] `java/navigation/RolaNavHost.kt`: pasarle `lrclib` (ya se recoge ahí) a `LyricsScreen`.
- [ ] T003 [US1] `androidTest/feature/lyrics/LyricsScreenTest.kt`:
  - Con el interruptor apagado no existe `cambiar_letra`; encendido sí.
  - Al cambiar el valor con la pantalla abierta, el botón aparece.

## Phase 2: Historia 2 · Duración en horas (P1) · `feat(core)`
- [ ] T004 [US2] `java/core/media/Duration.kt`: `formatTotal(ms)` según DEC-34 (research §2; FR-003).
- [ ] T005 [P] [US2] `test/core/media/DurationTest.kt`: casos 0 s, 59 s, 60 s, 32 min, 59 min 40 s, 1 h, 120 min, 1 174 min, y 1 min 29 s sumados de canciones (FR-003).
- [ ] T006 [US2] Usar `formatTotal` en `java/feature/library/AlbumScreen.kt` y `java/feature/playlists/PlaylistScreen.kt`.
  - La lista vacía sigue sin total.
  - Quitar los textos `minutos` y `menos_de_un_minuto` si ya nadie los usa (FR-003, FR-004).

## Phase 3: Historia 3 · Cerrar deslizando (P2) · `feat(player)`
- [ ] T007 [US3] `java/feature/player/Swipe.kt`: `Modifier.cerrarDeslizando(reduce, onClose)` (research §3).
  - `draggable` vertical para la barra y las zonas sin scroll.
  - `NestedScrollConnection` para el contenido cuando la lista ya está arriba.
  - Al soltar decide `swipeCommits`; si no cierra, vuelve con resorte.
  - Cubre FR-005 y FR-006.
- [ ] T008 [US3] `java/navigation/RolaNavHost.kt`: aplicarlo a las capas de Cola y Letras (FR-007).
- [ ] T009 [US3] `androidTest/feature/player/QueueScreenTest.kt` y `LyricsScreenTest.kt`:
  - Deslizar desde la barra cierra.
  - Un deslizamiento corto no cierra.
  - Arrastrar el asa no cierra.
  - Con la lista desplazada, deslizar el contenido no cierra.

## Phase 4: Historia 4 · Buscar con recientes (P1) · `feat(search)`
- [ ] T010 [US4] Base de datos (data-model; FR-009, FR-013):
  - `java/core/database/Entities.kt`: agregar `SearchRecentEntity`.
  - `java/core/database/SearchRecentDao.kt`: `recent()`, `add`, `remove`, `takeAll`, `restore` (tope de 8).
  - `RolaDatabase` v4 con `AutoMigration(3, 4)`.
  - `PlaylistDao.forgetSong` también borra la reciente.
- [ ] T011 [US4] `java/core/data/SearchRecents.kt` (FR-011, FR-013):
  - Recientes existentes, cruzadas con `songs`.
  - `record`, `remove` y `clear`, los dos últimos devuelven cómo deshacer; `null` si falla el disco.
  - Instanciarlo en `AppContainer`.
- [ ] T012 [US4] `java/feature/search/SearchScreen.kt` (Figma 123:3520 / 123:3618; FR-008, FR-010, FR-012, FR-014):
  - Sin foco al entrar.
  - Sección «Recientes» con «Borrar» y filas `SongRow` con ×.
  - Visible solo con el campo vacío y al menos una reciente.
- [ ] T013 [US4] `java/navigation/RolaNavHost.kt` y `res/values/strings.xml` (FR-009, FR-011):
  - Registrar la canción al reproducirla desde Buscar.
  - Conectar × y «Borrar» con sus avisos y «Deshacer».
- [ ] T014 [P] [US4] Pruebas de base de datos:
  - `androidTest/core/database/SearchRecentDaoTest.kt`: máximo 8; una repetida sube sin duplicarse; `forgetSong` la quita; «Deshacer» la devuelve.
  - `MigrationTest`: migración 3 → 4.
- [ ] T015 [US4] `androidTest/feature/search/SearchScreenTest.kt`:
  - Sin teclado al entrar.
  - Los recientes aparecen con el campo vacío y desaparecen al escribir.
  - × y «Borrar» llaman a sus acciones.

## Phase 5: Cierre
- [ ] T016 `design-critique` de Buscar con recientes contra Figma, en oscuro y en claro.
- [ ] T017 Comprobaciones manuales de `quickstart.md` y capturas `t12-*`.

## Dependencias
- Las fases son independientes entre sí; se hacen en orden para tener commits atómicos.
- Dentro de D: T010 → T011 → T012/T013 → T014/T015.
