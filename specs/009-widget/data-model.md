# Modelo de datos: Widget

**Fecha**: 2026-12-05 · **Spec**: [spec.md](spec.md)

No hay tablas ni claves nuevas. Todo se deriva de lo que ya existe.

## NowPlaying (en memoria, `AppContainer`)

| Campo | Tipo | Notas |
|---|---|---|
| `mediaId` | Long | id del MediaStore de la canción actual |
| `isPlaying` | Boolean | si suena |

- Lo escribe `PlaybackService` cuando cambian la canción o el estado; `null` si la cola está vacía o el servicio se destruye.
- No se guarda: tras un reinicio manda la reproducción guardada (DEC-31).

## WidgetState (derivado, puro)

```text
WidgetState
├── Song(song: Song, playing: Boolean)   # estados 1 y 2 de la spec
└── Empty                                # estado 3 y sin permiso: toda la tarjeta abre Rola
```

Regla `widgetState(nowPlaying, savedId, songs, hasPermission)`:

1. Sin permiso de música → `Empty` (FR-013).
2. `nowPlaying` con una canción que existe → `Song(esa, nowPlaying.isPlaying)` (FR-010).
3. Si no, `savedId` de una canción que existe → `Song(esa, playing = false)` (FR-011).
4. Si no → `Empty` (FR-012).

Una canción que ya no está en el MediaStore no se muestra (caso límite «se borra del teléfono»).

## Fila «Agregar widget» (derivado, puro)

`addWidgetAction(hasWidget, pinSupported)`:

| hasWidget | pinSupported | Acción | Subtítulo | A la derecha |
|---|---|---|---|---|
| sí | — | `ALREADY`: aviso «Ya está en tu inicio» | «Ya está en tu inicio» | palomita |
| no | no | `STEPS`: hoja de pasos | «Ponlo en tu pantalla de inicio» | flecha |
| no | sí | `PIN`: pide al inicio + aviso «Confirma en tu inicio» con «Ver pasos» | «Ponlo en tu pantalla de inicio» | flecha |

## Fuentes existentes que se leen

- `PlaybackStore.load()` (DEC-31): `ids[progress.index]` es la canción guardada.
- `AppContainer.songs`: metadatos y URI de la carátula.
- `PreferencesRepository.theme`: tema del widget.
