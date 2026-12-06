# Tareas: Borrar historial y tope

**Entrada**: documentos de `specs/010-historial/` (plan, spec, research, data-model, quickstart)
**Pruebas**: pedidas por la tarea 11 (Paso A6): Room del tope, de borrar y de restaurar; Compose de la fila y del aviso.

Rutas abreviadas: `java/` = `app/src/main/java/com/luis/rola/`, `androidTest/` = `app/src/androidTest/java/com/luis/rola/`.

## Phase 1: Setup

- [x] T001 Agregar los textos `borrar_historial` («Borrar historial»), `borrar_historial_texto` («Quita «Escuchado hace poco» y los conteos»), `historial_borrado` («Historial borrado») y `historial_no_borrado` («No se pudo borrar el historial») en `app/src/main/res/values/strings.xml`

## Phase 2: Foundational

- [x] T002 En `java/core/database/HistoryDao.kt`: `all()` (todas las filas), `deleteAll()`, `restore(rows)` con `@Insert(onConflict = IGNORE)`, `trim()` que borra lo que pase de 5 000 («ORDER BY played_at DESC, id DESC LIMIT 5000»), y `add` y `restore` como `@Transaction` que insertan y luego llaman a `trim()` (FR-009); sin cambio de esquema

## Phase 3: Historia 1 · Borrar el historial (P1) 🎯 MVP

**Objetivo**: la fila borra todo al instante, con «Deshacer» mientras se ve el aviso.
**Prueba independiente**: borrar con historial lleno y ver Inicio como SCR-11; borrar y «Deshacer» y ver Inicio como antes.

- [x] T003 [US1] `HistoryRepository.clear(): (suspend () -> Unit)?` en `java/core/data/HistoryRepository.kt`: lee `all()` y `deleteAll()` en una transacción y devuelve la acción que llama a `restore` con esas filas (mismos `id` y `played_at`); devuelve `null` si hay `SQLiteException` (research §4)
- [x] T004 [US1] Fila «Borrar historial» en `java/feature/settings/SettingsScreen.kt`: en BIBLIOTECA tras «Carpeta de letras», con `Divisor()`, `Fila(R.drawable.ic_delete, R.string.borrar_historial, stringResource(R.string.borrar_historial_texto))` sin flecha, y el parámetro `onClearHistory: () -> Unit = {}` (FR-001, FR-010, FR-011; Figma 117:3520 / 117:3532)
- [x] T005 [US1] En `java/navigation/RolaNavHost.kt`, `onClearHistory`: `container.history.clear()`; si devuelve la acción, `avisar(historial_borrado, deshacer, acción)`; si es `null`, `avisar(historial_no_borrado)` (FR-003 a FR-005, FR-007)
- [x] T006 [P] [US1] Prueba Room en `androidTest/core/database/RolaDatabaseTest.kt`: borrar deja la tabla vacía y no toca favoritas, listas, cola ni letras; restaurar devuelve las mismas filas con sus fechas, también si entre tanto se registró una nueva (FR-002, FR-004, FR-006)
- [x] T007 [P] [US1] Prueba Compose en `androidTest/feature/settings/SettingsScreenTest.kt`: la fila «Borrar historial» con su subtítulo existe y al tocarla llama a `onClearHistory`. El aviso vive en `RolaNavHost` (sin pruebas Compose propias); su «Deshacer» se cubre en T006 (repositorio) y a mano en T009

## Phase 4: Historia 2 · Tope de 5 000 (P2)

**Objetivo**: el historial nunca pasa de 5 000 y guarda las más recientes.
**Prueba independiente**: con 5 000 filas, registrar una más y ver 5 000 con la más vieja fuera.

- [x] T008 [P] [US2] Prueba Room en `androidTest/core/database/RolaDatabaseTest.kt`: 5 001 inserciones dejan 5 000 y quedan las más nuevas; con menos de 5 000 no se borra nada (FR-009)

## Phase 5: Polish

- [x] T009 Prueba manual de `quickstart.md` en el emulador (borrar, deshacer, dejar que se agote el aviso, Inicio vacío, volver a escuchar; con el historial cerca de 5 000, el aviso sale en menos de 1 s, SC-001) y capturas `t11-ajustes-historial.png` (oscuro y claro), `t11-historial-borrado.png`, `t11-inicio-vacio.png`
- [x] T010 `design-critique` de la fila contra Figma 117:3520 / 117:3532 y nota en el reporte

## Dependencias

- T001 → T004, T005. T002 → T003 → T005. T006 y T008 dependen de T002 (y T006 de T003).
- Historia 2 solo necesita T002; puede probarse sin la fila.

## Paralelo

- T006, T007 y T008 tocan archivos distintos de los de producción y pueden escribirse a la vez.

## Estrategia

- MVP: Fases 1 a 3 (borrar con «Deshacer»). Después el tope (Fase 4) y el pulido.
