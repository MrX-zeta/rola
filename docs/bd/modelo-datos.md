# Modelo de datos

Todo es local. Las canciones no se copian: se leen del MediaStore de Android, y `media_id` es su `MediaStore.Audio.Media._ID`. Room (`rola.db`, versión 4) guarda lo que el MediaStore no sabe; dos DataStore guardan valores sueltos. El esquema exportado está en `app/schemas/`.

## Room

```mermaid
erDiagram
    playlists ||--o{ playlist_songs : "contiene (se borra con su lista)"
    playlists {
        INTEGER id PK
        TEXT name
        INTEGER created_at
        INTEGER updated_at
    }
    playlist_songs {
        INTEGER playlist_id PK, FK
        INTEGER media_id PK
        INTEGER position
        INTEGER added_at
    }
    favorites {
        INTEGER media_id PK
        INTEGER added_at
    }
    play_history {
        INTEGER id PK
        INTEGER media_id
        INTEGER played_at
    }
    search_recents {
        INTEGER media_id PK
        INTEGER played_at
    }
    playback_queue {
        INTEGER position PK
        INTEGER media_id
        INTEGER play_order
    }
    lyrics {
        INTEGER media_id PK
        TEXT source
        INTEGER synced
        TEXT content
        INTEGER offset_ms
        INTEGER lrclib_id
        REAL duration_s
        INTEGER saved_at
    }
```

| Tabla | Qué guarda |
|---|---|
| `favorites` | Canciones marcadas, con la fecha. |
| `playlists` | Listas propias. |
| `playlist_songs` | Canciones de cada lista y su orden; una canción va una sola vez por lista. |
| `play_history` | Una fila por escucha que contó: «Escuchado hace poco» y los conteos. Tope de 5 000 filas. |
| `search_recents` | Canciones reproducidas desde Buscar, una fila por canción. Tope de 8. |
| `playback_queue` | La cola guardada: `position` es el lugar en la lista de Media3 y `play_order`, el lugar en que suena (aleatorio). |
| `lyrics` | Una letra guardada por canción: `source` es `local` o `lrclib`, con su desfase (±10 s). |

## DataStore

**`rola_ajustes`** (preferencias):

| Clave | Tipo | Qué es |
|---|---|---|
| `onboarding_completed` | booleano | Ya se vio la bienvenida. |
| `sort_order` | texto | Orden de la biblioteca, por ejemplo `TITLE_ASC`. |
| `theme` | texto | `system`, `dark` o `light` (por defecto, oscuro). |
| `last_scan_at` | número | Hora del último «Escanear medios». |
| `lrclib_enabled` | booleano | «Buscar letras en internet»; viene apagado. |
| `lyrics_folder_uri` | texto | Carpeta de letras elegida con el selector del sistema. |

**`rola_reproduccion`** (dónde va la música; se escribe cada ~5 s y, si se daña, empieza de cero):

| Clave | Tipo | Qué es |
|---|---|---|
| `indice` | número | Canción actual, como lugar en la cola. |
| `minuto_ms` | número | Minuto de la canción, en milisegundos. |
| `aleatorio` | booleano | Aleatorio encendido. |
| `repetir` | texto | `OFF`, `ALL` o `ONE`. |
| `origen` | texto | De dónde salió la cola (una lista, un álbum…); sin valor, Biblioteca. |
