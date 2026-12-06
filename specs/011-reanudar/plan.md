# Plan de implementación: Reanudar con la app cerrada

**Carpeta**: `specs/011-reanudar` | **Fecha**: 2026-12-05 | **Spec**: [spec.md](spec.md)

## Resumen
Se declara el receptor de botones de Media3 para que el play de audífonos y de la tarjeta de medios arranque el servicio con la app cerrada, y se implementa `onPlaybackResumption` reutilizando la restauración de DEC-31 (ver [research.md](research.md) §2). El widget no cambia.

## Contexto técnico
**Lenguaje**: Kotlin · **Dependencias**: Media3 1.11.1 (ya en el proyecto), ninguna nueva · **Almacenamiento**: TBL-QUEUE y DataStore de DEC-31, sin cambios · **Pruebas**: JUnit de `PlaybackStoreTest` (ya cubre canción borrada, ninguna existente y sin cola), manual en el emulador con `KEYCODE_MEDIA_PLAY` · **Plataforma**: minSdk 30.

## Revisión de la constitución
| Artículo | Cómo se cumple | Estado |
|---|---|---|
| I. El grafo manda | PEND-11 y DEC-31 tal cual; DEC-31 no cambia. | ✅ |
| II. Sin conexión | Nada de red. | ✅ |
| VII. La música no se interrumpe ni empieza sola (INV-11) | Solo suena tras un play explícito. | ✅ |
| VIII. Arquitectura | Todo en `core/media` y el manifiesto. | ✅ |
| X. Código mínimo | Reusa `restaurar()` y `keepExisting`; sin clases nuevas. | ✅ |

## Estructura
```text
app/src/main/AndroidManifest.xml                     # receptor MediaButtonReceiver
app/src/main/java/com/luis/rola/core/media/PlaybackService.kt   # restauración como Deferred + onPlaybackResumption
```
Sin `data-model.md` ni `contracts/`: no hay datos nuevos ni interfaces externas.
