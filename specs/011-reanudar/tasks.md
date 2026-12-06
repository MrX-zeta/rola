# Tareas: Reanudar con la app cerrada

Rutas: `java/` = `app/src/main/java/com/luis/rola/`.

## Phase 1: Historia 1 · Reanudar (P1) 🎯 MVP
- [ ] T001 [US1] Declarar `androidx.media3.session.MediaButtonReceiver` (exportado, acción `android.intent.action.MEDIA_BUTTON`) en `app/src/main/AndroidManifest.xml` (FR-001)
- [ ] T002 [US1] En `java/core/media/PlaybackService.kt`: guardar la restauración de `onCreate` como `Deferred` y añadir `onPlaybackResumption` que lo espera y devuelve un futuro fallido para que Media3 dé play a la cola ya restaurada (research §2; FR-001, FR-002, FR-005, FR-007)

## Phase 2: Historia 2 · Nada que reanudar (P2)
- [ ] T003 [P] [US2] Confirmar que `app/src/test/java/com/luis/rola/core/media/PlaybackStoreTest.kt` ya cubre lo guardado con una canción borrada, sin ninguna existente y sin cola (FR-002, FR-003); no se añade prueba si siguen pasando

## Phase 3: Polish
- [ ] T004 Prueba manual de `quickstart.md` en el emulador (pasos 1 a 6; SC-001 a SC-004), incluido el widget con la app cerrada (FR-006)
- [ ] T005 Anotar en el reporte que la prueba con audífonos en el Redmi queda para Brian

## Dependencias
T001 y T002 juntas forman la función; T003 es independiente; T004 después de T001–T002.
