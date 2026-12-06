# Modelo de datos: Borrar historial y tope

## Reproducción (`play_history`, TBL-HISTORY) · sin cambios de esquema

| Campo | Tipo | Regla |
|---|---|---|
| `id` | Long, autoincremental | Se conserva al restaurar con «Deshacer». |
| `media_id` | Long | Canción de MediaStore; puede no existir ya en el teléfono (Inicio la omite). |
| `played_at` | Long (ms) | Se conserva al restaurar. |

**Reglas nuevas**
- Nunca más de 5 000 filas: al insertar se borran las de menor `played_at` (desempate por `id`) que pasen de 5 000 (FR-009).
- Borrar el historial quita todas las filas en una transacción (FR-002).

## Borrado pendiente · solo en memoria

- Lista de filas borradas, capturada por la acción «deshacer» que devuelve `HistoryRepository.clear()`.
- Vive mientras el aviso está visible; desaparece al cerrarse el aviso o la app (FR-005).
- Restaurar: insertar las filas con sus `id`, ignorar choques y aplicar el tope.

## Lo que no cambia

Favoritas, listas, cola guardada (`playback_queue`), letras y preferencias (FR-006).
