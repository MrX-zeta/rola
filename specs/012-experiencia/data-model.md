# Modelo de datos: Experiencia y cierre

## search_recents (TBL-SEARCH-RECENTS) · Room v4
| Campo | Tipo | Regla |
|---|---|---|
| `media_id` | INTEGER, clave primaria | id del MediaStore; una fila por canción |
| `played_at` | INTEGER (ms) | se actualiza al repetir |

- Máximo 8 filas: tras cada registro o «Deshacer» se borran las más viejas.
- Una canción borrada por la app (DEC-08) se elimina en la misma transacción que `forgetSong`. Una borrada fuera de la app se oculta al mostrar.
- Migración 3 → 4 automática: solo crea la tabla.
