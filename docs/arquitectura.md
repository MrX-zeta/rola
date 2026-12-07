# Arquitectura de Rola

Una app Android de un solo módulo (`:app`), MVVM y flujo unidireccional: el estado baja de las ViewModel a las pantallas y los eventos suben como llamadas. Código en `app/src/main/java/com/luis/rola/`.

## Capas

| Capa | Paquetes | Qué hace |
|---|---|---|
| Interfaz | `feature/*`, `navigation` | Pantallas en Compose, sus ViewModel y las rutas. `feature/widget` es el widget de Glance. |
| Reproducción | `core/media` | `PlaybackService` (`MediaSessionService` de Media3 con ExoPlayer), `PlayerConnection` (un `MediaController` para la interfaz) y `PlaybackStore` (guarda la cola). |
| Datos | `core/data`, `core/database`, `core/lyrics` | MediaStore, Room, DataStore, el cliente de LRCLIB y la carpeta de letras. |
| Diseño | `core/designsystem` | Tema, colores, tipografía, formas, espacios y movimiento (`Motion.kt`). |

## `AppContainer`

Inyección a mano, sin librería. `RolaApp` crea un solo `AppContainer` al arrancar el proceso, y este arma:

- la base de Room (`rola.db`) y los dos DataStore (`rola_ajustes` y `rola_reproduccion`);
- una sola consulta compartida al MediaStore (`songs`), que caduca si nadie la mira;
- los repositorios (`library`, `history`, `searchRecents`, `lyrics`, `preferences`, `scanner`);
- `PlayerConnection` y `playback` (la cola guardada);
- `nowPlaying`, lo que suena, que escribe el servicio y lee el widget.

Cada ViewModel se crea con `viewModelFactory` y recibe solo lo que usa del contenedor.

## Reproducción

```mermaid
flowchart LR
    UI["Pantallas (Compose)"] -- "órdenes" --> PC["PlayerConnection<br/>(MediaController)"]
    PC --> S["PlaybackService<br/>(MediaSession + ExoPlayer)"]
    S -- "estado" --> PC
    PC -- "PlayerState" --> UI
    S --> W["nowPlaying → widget"]
    S --> G["PlaybackStore<br/>Room + DataStore"]
```

- La música vive en el servicio, no en la interfaz: cerrar una pantalla nunca la detiene (INV-11).
- La interfaz manda órdenes por `PlayerConnection` y recibe un `PlayerState` que solo cambia con eventos (sin reloj).
- Cada cambio de cola se guarda en Room (`playback_queue`); la canción, el minuto, los modos y el origen van al DataStore `rola_reproduccion` cada ~5 s.

## Restauración

1. Al crearse, `PlaybackService` lee la cola guardada y quita las canciones que ya no existen en el MediaStore.
2. Carga la cola con la canción y el minuto, el modo de repetir, el aleatorio con su orden guardado y el origen, y la prepara **en pausa**: nunca suena sola.
3. Si el botón de reproducir de unos audífonos despierta al servicio con la app cerrada, Media3 pide la reanudación (`onPlaybackResumption`). El servicio espera a terminar de restaurar y entonces suena esa misma cola.

## Regla de dependencias

- `feature/*` usa `core/*`; ninguna `feature` conoce a otra ni a `navigation`.
- `core` no depende de `feature`, con una excepción: `PlaybackService` publica `NowPlaying`, el estado que dibuja el widget (`feature/widget`).
- Colores, tipografía, formas y espacios salen solo de `core/designsystem` (INV-04).
- La única red es LRCLIB (`core/lyrics`), y solo si el usuario la enciende (INV-01).
