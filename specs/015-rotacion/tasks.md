# Tareas: Rotación del teléfono

**Entrada**: [spec.md](spec.md), [plan.md](plan.md), [research.md](research.md), [data-model.md](data-model.md), [quickstart.md](quickstart.md)
**Pruebas**: pedidas por la tarea 16 (Parte D).
**Rutas**: `app/src/main/java/com/luis/rola/` = `main/`; `app/src/test/java/com/luis/rola/` = `test/`; `app/src/androidTest/java/com/luis/rola/` = `aTest/`.

## Fase 1 · Preparación
- [ ] T001 Comprobar que el emulador tiene canciones en `Music/` y la app de depuración instalada (guía en quickstart.md)

## Fase 2 · Fundamentos (bloquean las historias)
- [ ] T002 Crear `main/core/designsystem/Horizontal.kt` con `enHorizontal()` (orientación horizontal de `LocalConfiguration`) y la marca `EntradaMostrada` + `rememberEntradaMostrada()`: guarda «Int (identidad de la actividad; 0 = nunca)»; `alGirar` es verdadero si la guardada no es 0 y es de otra actividad; `marcar()` guarda la actual y apaga `alGirar`
- [ ] T003 [P] JUnit de `EntradaMostrada` en `test/core/designsystem/EntradaMostradaTest.kt` (nunca mostrada, misma actividad, otra actividad, marcar)

## Fase 3 · Historia 1: Giro el teléfono y todo sigue donde estaba (P1)
**Objetivo**: FR-002 a FR-007. **Prueba independiente**: escenarios 1–4 de quickstart.md.
- [ ] T004 [US1] Pestaña dueña: con ruta `null` usar la guardada, sin sobrescribirla, en `main/navigation/RolaNavHost.kt`
- [ ] T005 [P] [US1] Menús ⋮ con `rememberSaveable` en `main/feature/library/SongMenu.kt`, `main/feature/library/AlbumScreen.kt` (2) y `main/feature/playlists/PlaylistsTab.kt`; revisar `main/feature/library/ArtistScreen.kt`
- [ ] T006 [US1] `Saver` de `ParaLista` («`ParaLista?` vía `Saver` ([LongArray ids, String detalle, Boolean grupo])», `null` no se guarda) y `eligiendo`/`paraAgregar` con `rememberSaveable` en `main/navigation/RolaNavHost.kt`
- [ ] T007 [P] [US1] JUnit del `Saver` de `ParaLista` en `test/navigation/ParaListaSaverTest.kt`
- [ ] T008 [P] [US1] `siguiendo` con `rememberSaveable`; si vuelve en `false`, reiniciar la cuenta de 4 s, en `main/feature/lyrics/LyricsScreen.kt`
- [ ] T009 [US1] Verificar en el emulador el scroll de la hoja de agregar canciones (FR-006); arreglar solo si se pierde, en `main/feature/playlists/AddSongsSheet.kt`
- [ ] T010 [US1] Compose con `recreate()` en `aTest/navigation/RotacionTest.kt`: pestaña en un álbum de Biblioteca, texto de Buscar, hoja del temporizador abierta, cola abierta, letras abiertas (opciones), menú ⋮ abierto

## Fase 4 · Historia 2: La música no se entera del giro (P1)
**Objetivo**: FR-008. **Prueba independiente**: escenario 7.
- [ ] T011 [US2] Prueba en `aTest/navigation/RotacionTest.kt`: con música sonando, `recreate()` deja el mismo `mediaItemIndex` y la posición sigue avanzando

## Fase 5 · Historia 3: Las entradas no se repiten (P2)
**Objetivo**: FR-009, FR-010. **Prueba independiente**: escenarios 5–6.
- [ ] T012 [US3] `rememberRelojCascada` usa `EntradaMostrada` (si `alGirar`, salta al final) en `main/feature/library/Cascada.kt` (cubre Inicio y Buscar)
- [ ] T013 [P] [US3] Abanico (vista 1) y sin conexión (vista 3) usan `EntradaMostrada` en `main/feature/onboarding/OnboardingIllustrations.kt`
- [ ] T014 [US3] Compose en `aTest/feature/onboarding/OnboardingRotacionTest.kt`: la página se conserva al recrear y el abanico queda en su final (propiedad de semántica `ProgresoAbanico` = 1 en el primer cuadro)

## Fase 6 · Historia 4: En horizontal todo se ve (P2)
**Objetivo**: FR-011 a FR-015. **Prueba independiente**: escenario 8 (capturas).
- [ ] T015 [US4] Márgenes laterales de `safeDrawing` en la raíz de `main/MainActivity.kt`
- [ ] T016 [US4] Barra inferior en una fila en horizontal en `main/navigation/RolaNavHost.kt`
- [ ] T017 [P] [US4] Reproduciendo horizontal en `main/feature/player/NowPlayingScreen.kt`
- [ ] T018 [P] [US4] Letras horizontal (líneas a la izquierda, controles a la derecha) en `main/feature/lyrics/LyricsScreen.kt`
- [ ] T019 [P] [US4] Abecedario que se ajusta al alto en `main/feature/library/AlphabetBar.kt`; título y chips en una fila en `main/feature/library/LibraryScreen.kt`
- [ ] T020 [P] [US4] Título y campo en una fila en `main/feature/search/SearchScreen.kt`
- [ ] T021 [P] [US4] Onboarding horizontal (página en fila, indicador y botón en fila) en `main/feature/onboarding/OnboardingScreen.kt`; permiso en dos columnas en `main/feature/onboarding/PermissionScreen.kt`
- [ ] T022 [US4] Revisar en el emulador Inicio, álbum, artista, lista, Ajustes y sus hijas en horizontal; corregir solo lo tapado o deformado

## Fase 7 · Cierre
- [ ] T023 Capturas `ai/handoff/capturas/t16-*.png` (horizontal, oscuro; Reproduciendo y Biblioteca también en claro) y `design-critique` sobre ellas
- [ ] T024 Suites completas: `testDebugUnitTest`, `connectedDebugAndroidTest`, `lintDebug`; anotar números
- [ ] T025 `ponytail-review` sobre el diff antes de cada commit

## Dependencias
- T002 antes de T012–T014. T004–T009 independientes entre sí salvo T004/T006 (mismo archivo, en orden).
- T016 después de T004/T006 (mismo archivo). T010, T011 y T014 después de su implementación.
- Historias 1 y 2 son el MVP (lo que DEC-38 exige primero); la 3 y la 4 se suman sin depender una de otra.

## Paralelo
- Historia 1: T005, T007 y T008 a la vez (archivos distintos).
- Historia 4: T017–T021 a la vez.

## Estrategia
MVP = Historias 1 y 2 (nada se pierde y la música sigue). Luego la 3 (entradas) y la 4 (horizontal), cada una en su commit.
