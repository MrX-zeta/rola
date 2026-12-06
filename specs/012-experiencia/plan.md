# Plan de implementación: Experiencia y cierre

**Carpeta**: `specs/012-experiencia` | **Fecha**: 2026-12-06 | **Spec**: [spec.md](spec.md)

## Resumen
Cuatro mejoras pequeñas, un commit cada una (ver [research.md](research.md)):
- **A**: el botón «Cambiar letra» de Letras (SCR-60) se dibuja solo con LRCLIB encendido.
- **B**: una función `formatTotal` en `core/media/Duration.kt` para todos los totales (Álbum, Lista y Favoritas).
- **C**: un modificador de cierre deslizando, en `feature/player/Swipe.kt`, que envuelve las capas de Cola y Letras en `RolaNavHost`.
- **D**: tabla `search_recents` (Room v4, migración automática), un repositorio pequeño y la sección «Recientes» en Buscar, que ya no pide el foco al entrar.

## Contexto técnico
- **Lenguaje**: Kotlin, Compose (BOM 2026.09.00).
- **Dependencias nuevas**: ninguna.
- **Almacenamiento**: Room 3 → 4 con `AutoMigration` (solo agrega una tabla).
- **Pruebas**:
  - JUnit de `formatTotal`.
  - Room instrumentadas: `SearchRecentDao` y `MigrationTest` 3→4.
  - Compose: Letras sin «Cambiar letra», cierre deslizando y Buscar.
- **Plataforma**: minSdk 30.

## Revisión de la constitución
| Artículo | Cómo se cumple | Estado |
|---|---|---|
| I. El grafo manda | DEC-11, 33, 34 y 35 tal cual. La diferencia SCR-61/SCR-60 la confirmó Brian y va al reporte. | ✅ |
| II. Sin conexión | A quita la única ruta que mostraba «Sin conexión» con LRCLIB apagado. Nada de red nueva. | ✅ |
| III. Datos del usuario | Recientes solo guarda ids y horas, nunca textos buscados. La migración no toca tablas existentes. | ✅ |
| IV. Tokens | Recientes usa `SongRow`, tipografías y espacios del tema. | ✅ |
| V. Retroalimentación | × y «Borrar» con aviso y «Deshacer» (DEC-32). | ✅ |
| VI. Accesibilidad | × de 48 dp con «Quitar «título» de recientes». Con reducir movimiento la capa no se desplaza, igual que Reproduciendo. | ✅ |
| VII. Reproducción | Cerrar capas no toca el reproductor. | ✅ |
| VIII. Arquitectura | `core/database`, `core/data` y `feature/search|player|lyrics`. | ✅ |
| IX. Pruebas | Las de la tarea, paso 6. | ✅ |
| X. Código mínimo | Reusa `swipeCommits`, `SongRow`, el patrón de deshacer de `HistoryDao` y `forgetSong`. | ✅ |

## Estructura
```text
app/src/main/java/com/luis/rola/
  core/media/Duration.kt                 # formatTotal (B)
  core/database/Entities.kt              # SearchRecentEntity (D)
  core/database/SearchRecentDao.kt       # nuevo (D)
  core/database/RolaDatabase.kt          # v4 + AutoMigration(3, 4) (D)
  core/database/PlaylistDao.kt           # forgetSong también borra la reciente (D)
  core/data/SearchRecents.kt             # repositorio: recientes existentes, registrar, quitar, borrar con deshacer (D)
  AppContainer.kt                        # instancia el repositorio (D)
  feature/lyrics/LyricsScreen.kt         # parámetro lrclibEnabled (A)
  feature/library/AlbumScreen.kt, feature/playlists/PlaylistScreen.kt   # formatTotal (B)
  feature/player/Swipe.kt                # Modifier.cerrarDeslizando (C)
  feature/search/SearchScreen.kt         # sin foco al entrar + Recientes (D)
  navigation/RolaNavHost.kt              # cableado de A, C y D
app/schemas/.../4.json                   # generado por Room
```
El modelo de datos está en [data-model.md](data-model.md). No hay `contracts/`: no hay interfaces externas.
