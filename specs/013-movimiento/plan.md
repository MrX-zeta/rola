# Plan de implementación: Movimiento

**Carpeta**: `specs/013-movimiento` | **Fecha**: 2026-12-06 | **Spec**: [spec.md](spec.md)

## Resumen
Ocho grupos, un commit cada uno, en el orden de la tarea (ver [research.md](research.md)):
1. **Tokens y cascada**: constantes nuevas en `RolaMotion` (`core/designsystem/Motion.kt`); la cascada usa 40/300 ms y 12 dp.
2. **Reproducir/pausa, repetir y aleatorio**: un botón de reproducir compartido por mini tarjeta y Reproduciendo, con escala al pulsar; `ModeButton` con pulso, color animado y háptica; el «1» de repetir como capa aparte.
3. **Reproduciendo**: carátula, título y artista con fundido cruzado; colores de portada a 400 ms sin pasar por el neutro; tiempos de abrir y cerrar.
4. **Corazón**: 0.6 → 1.25 → 1 y ráfaga de 600 ms; desmarcar en 250 ms.
5. **Barras «sonando»**: componente `EqualizerBars` en el sistema de diseño, dibujado (sin recomponer), y `LocalPlaying` para saber si suena sin pasar parámetros por todas las pantallas.
6. **Chips de Biblioteca**: `AnimatedContent` con dirección según el orden de `LibraryTab`; fondo del chip animado; la cascada ya no se repite al cambiar de chip.
7. **Entrar a lista, álbum y artista**: transiciones propias en esos `composable` del `NavHost`.
8. **Borrado**: `animateItem` con los tiempos de DEC-28 en cola, lista/Favoritas, letras descargadas, Biblioteca, álbum y artista.

## Contexto técnico
- **Lenguaje**: Kotlin, Compose (BOM 2026.09.00), Material 3, Navigation Compose.
- **Dependencias nuevas**: ninguna.
- **Almacenamiento**: sin cambios.
- **Recursos nuevos**: `ic_repeat_digito.xml` (solo el «1» de `ic_repeat_one`, mismo trazo).
- **Pruebas**:
  - JUnit: progreso de la cascada por índice y tiempo; dirección del desplazamiento entre chips.
  - Compose: barras solo en la fila actual; con `LocalReduceMotion = true`, sin escala ni desplazamiento en cada grupo.
- **Medición**: compilación `perfil`, biblioteca de 2 000 canciones del emulador, `dumpsys gfxinfo` para cuadros lentos.
- **Plataforma**: minSdk 30.

## Revisión de la constitución
| Artículo | Cómo se cumple | Estado |
|---|---|---|
| I. El grafo manda | Valores de DEC-28 `pulido_2026_12` y DEC-36; dos dudas resueltas con Brian (spec, Aclaraciones). | ✅ |
| II. Sin conexión | Sin red. | ✅ |
| III. Datos del usuario | El borrado sigue usando `createDeleteRequest`; solo cambia cómo sale la fila. | ✅ |
| IV. Tokens | Todos los tiempos en `RolaMotion`; colores del tema (`primary`, acento de portada). | ✅ |
| V. Retroalimentación | Las animaciones acompañan los avisos con «Deshacer» de hoy; no los reemplazan. | ✅ |
| VI. Accesibilidad | Con reducir movimiento: instantáneo o fundido ≤ 100 ms; barras sin semántica (la fila ya dice el título). | ✅ |
| VII. Reproducción | Ningún cambio toca el reproductor. | ✅ |
| VIII. Arquitectura | `core/designsystem` (tokens, barras) y `feature/*`. | ✅ |
| IX. Pruebas | Las de la tarea, paso 6. | ✅ |
| X. Código mínimo | Reusa el reloj de la cascada, la transformación de contenedor de `PlayerSheet`, `animateItem` y `AnimatedContent`. | ✅ |

## Estructura
```text
app/src/main/java/com/luis/rola/
  core/designsystem/Motion.kt            # constantes (1), Modifier.alPulsar (2), filaAnimada (8)
  core/designsystem/EqualizerBars.kt     # nuevo: barras y LocalPlaying (5)
  feature/library/Cascada.kt             # valores nuevos + función pura del progreso (1)
  feature/library/LibraryScreen.kt       # chips con AnimatedContent, cascada solo al entrar (6), filas (8)
  feature/library/SongMenu.kt            # barras junto al ⋮ (5)
  feature/library/AlbumScreen.kt, ArtistScreen.kt          # barras (5), filas (8)
  feature/playlists/PlaylistScreen.kt    # barras (5), filas (8)
  feature/settings/SavedLyricsScreen.kt  # filas (8)
  feature/search/SearchScreen.kt         # barras en resultados y recientes (5)
  feature/player/NowPlayingScreen.kt     # PlayButton, ModeButton (2), carátula y textos (3)
  feature/player/MiniPlayer.kt           # usa PlayButton (2)
  feature/player/CoverColors.kt          # 400 ms, sin pasar por el neutro (3)
  feature/player/PlayerSheet.kt          # tiempos de abrir/cerrar (3)
  feature/player/FavoriteButton.kt       # (4)
  feature/player/QueueScreen.kt          # barras (5), filas (8)
  navigation/RolaNavHost.kt              # LocalPlaying (5), transiciones de hijas (7)
app/src/main/res/drawable/ic_repeat_digito.xml   # (2)
```
No hay `data-model.md` ni `contracts/`: no hay datos ni interfaces externas nuevas. Validación en [quickstart.md](quickstart.md).
