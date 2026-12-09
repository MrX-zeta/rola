# Rola

Reproductor de música para Android que toca lo que ya tienes en el teléfono, con letras sincronizadas y sin cuentas.

![Kotlin](https://img.shields.io/badge/Kotlin-2.4-7F52FF?logo=kotlin&logoColor=white) ![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white) ![Android](https://img.shields.io/badge/Android-minSdk%2030-3DDC84?logo=android&logoColor=white) ![Media3](https://img.shields.io/badge/audio-Media3-111111) ![Room](https://img.shields.io/badge/datos-Room-111111) ![Sin conexi%C3%B3n](https://img.shields.io/badge/red-solo%20LRCLIB%2C%20si%20t%C3%BA%20quieres-111111)

<p align="center"><img src="docs/readme/portada.png" alt="Pantallas de Rola: biblioteca, reproduciendo, letras, buscar y widget" width="100%"></p>

Este repositorio es **la app Android**. Rola no tiene servidor ni cuentas: todo vive en tu teléfono.

> En México una canción es una **rola**.

---

## Problema que resuelve

- **Las apps de streaming piden cuenta, conexión y datos** para tocar música que ya es tuya.
- **Muchos reproductores locales se sienten viejos:** sin letras sincronizadas, sin gestos y sin recordar dónde te quedaste.
- **Cerrar la app y perder la cola** es de lo más molesto: se pierde el orden, la canción y el minuto.
- **Las letras suelen ser un servicio aparte** que obliga a salir de la app o a enviar tu actividad a alguien.
- Rola lee el audio del teléfono, recuerda lo que escuchas y busca letras solo si tú lo permites.

---

## Responsabilidades principales de la app

- **Biblioteca:** canciones, álbumes, artistas y listas propias, con abecedario lateral, orden y búsqueda con «Recientes».
- **Reproducción:** mini tarjeta con gestos, pantalla de Reproduciendo con colores de la carátula, cola que se reordena arrastrando, temporizador de apagado y servicio multimedia que sigue sonando con la app cerrada.
- **Letras sincronizadas:** desde un archivo `.lrc` o desde LRCLIB, con corrección de desfase por canción.
- **Memoria:** guarda la cola, la canción y el minuto exacto, y los recupera en pausa; el botón de reproducir de los audífonos la reanuda con la app cerrada.
- **Widget de inicio:** carátula, título y tres botones, en 4×1 o 4×2.
- **Ajustes y legal:** tema claro, oscuro o del sistema, carpeta de letras, historial, aviso de privacidad, términos y licencias.

<p align="center">
  <img src="docs/readme/biblioteca.png" alt="Biblioteca" width="19%">
  <img src="docs/readme/reproduciendo.png" alt="Reproduciendo" width="19%">
  <img src="docs/readme/letras.png" alt="Letras sincronizadas" width="19%">
  <img src="docs/readme/buscar.png" alt="Buscar con recientes" width="19%">
  <img src="docs/readme/ajustes.png" alt="Ajustes" width="19%">
</p>

---

## Qué guarda y de dónde salen las letras

```mermaid
flowchart TD
    P["Reproduces una canción"] --> S["PlaybackService (Media3)"]
    S --> Q["Cola, canción, minuto, aleatorio, repetir y origen"]
    Q --> R[("Room: playback_queue<br/>DataStore: rola_reproduccion")]
    R --> V["Al volver: se restaura en pausa<br/>(nunca suena sola)"]
    H["Play en audífonos<br/>con la app cerrada"] --> V
```

```mermaid
flowchart TD
    L["Abres Letras de una canción"] --> A["1 · Letra guardada en Rola"]
    A -- "no hay" --> B["2 · Archivo .lrc en la carpeta que elegiste"]
    B -- "no hay" --> O["Eliges: otra carpeta o «En internet»"]
    O -- "En internet" --> C{"¿«Buscar letras<br/>en internet» encendido?"}
    C -- "sí" --> D["3 · LRCLIB"]
    C -- "no" --> J["Te lleva a Ajustes para encenderlo"]
    D -- "no hay" --> E["Sin letra"]
```

**Rola envía a LRCLIB, solo si lo activas y tú pides la búsqueda:**

- el título, el artista, el álbum y la duración de la canción;
- un `User-Agent` con el nombre y la versión de Rola.

**Rola nunca envía:**

- tus archivos de audio, tu biblioteca ni tu historial;
- tu identidad (no hay cuentas ni identificadores);
- nada a analítica o publicidad: no hay.

---

## Flujo general

- **Primer arranque:** tres pantallas de bienvenida y permiso de audio; luego lee la música del teléfono (MediaStore).
- **Escuchar:** al tocar una canción se arma la cola desde ahí; el servicio multimedia mantiene la reproducción con la app cerrada.
- **Letras:** primero lo guardado, luego el `.lrc` de tu carpeta y, si lo pides y lo activaste, LRCLIB.
- **Volver:** se restaura la cola donde la dejaste, en pausa. Desde audífonos, el play la reanuda.
- **Borrar una canción:** siempre pasa por el aviso del sistema de Android.
- **Cerrar o desinstalar:** los datos son locales; la copia de seguridad de Android está apagada.

---

## Estructura interna

Código en `app/src/main/java/com/luis/rola/`, con arquitectura MVVM y flujo unidireccional ([docs/arquitectura.md](docs/arquitectura.md)). Un solo módulo (`app`) y dependencias a mano con `AppContainer`.

| Carpeta | Para qué sirve |
|---|---|
| `core/designsystem` | Tema, tipografías, colores, movimiento (`Motion.kt`) y componentes reutilizables |
| `core/media` | Servicio multimedia (ExoPlayer), restauración de la cola y reanudación con audífonos |
| `core/data` | Lectura del MediaStore, repositorios y DataStore |
| `core/database` | Room: tablas y consultas |
| `core/lyrics` | Archivos `.lrc`, carpeta de letras y cliente de LRCLIB |
| `navigation` | Barra de navegación y rutas |
| `feature/*` | `home`, `library`, `playlists`, `search`, `player`, `lyrics`, `settings`, `widget` y `onboarding` |

**Base de datos local (Room):**

- `favorites`: canciones marcadas, por fecha.
- `playlists` y `playlist_songs`: listas propias y su orden.
- `play_history`: lo escuchado hace poco y los conteos (tope de 5 000).
- `playback_queue`: la cola guardada con su orden real.
- `lyrics`: letras guardadas y su desfase.
- `search_recents`: las últimas 8 canciones reproducidas desde Buscar.

Diagrama y claves de DataStore: [docs/bd/modelo-datos.md](docs/bd/modelo-datos.md).

---

## Comunicación con otros servicios

- **MediaStore de Android:** de ahí salen los audios, y por ahí se borran, siempre con el aviso del sistema.
- **LRCLIB** ([lrclib.net](https://lrclib.net)): letras de la comunidad. Solo con «Buscar letras en internet» encendido (viene apagado) y cuando tú pides la búsqueda. Las respuestas se validan (tamaño, formato LRC y tiempos) y nunca bloquean la reproducción.
- **Nada más.** Sin analítica, sin publicidad y sin cuentas.

---

## Decisiones técnicas

- **Sin conexión primero.** Todo funciona sin red; la única conexión posible es LRCLIB y la decides tú.
- **Android 11 como mínimo.** Así borrar una canción siempre pasa por el aviso del sistema, sin permisos amplios de almacenamiento.
- **Lo guardado vuelve en pausa, nunca suena solo.** Abrir la app o reconectar unos audífonos no reproduce nada sin que lo pidas.
- **Una sola fila lleva animación continua.** Las barras de «sonando» solo existen en la canción actual y se quedan quietas en pausa, para no recomponer listas largas.
- **El movimiento es un conjunto de números en un archivo** (`Motion.kt`) y se apaga entero con «Quitar animaciones» de Android.
- **El widget no puede crecer sin límite.** Pide un tope de dos filas y, si el inicio del teléfono lo ignora (pasa en HyperOS), la tarjeta se queda de ese tamaño y el resto queda transparente.
- **R8 activo en release.** Una regla de `proguard-rules.pro` conserva un constructor que WorkManager (dentro de Glance) necesita; sin ella el widget se quedaba cargando.

<p align="center"><img src="docs/readme/widget.png" alt="Widget de Rola en 4×1" width="45%"></p>

---

## Privacidad y límites

**Protege:**

- **Tu biblioteca y tu historial:** nunca salen del teléfono.
- **Tu identidad:** no hay cuentas ni identificadores.
- **Respuestas de red malas:** LRCLIB se valida y tiene límite de tamaño y de tiempo.
- **Copias de seguridad:** `allowBackup` está apagado y se excluyen los datos del traspaso entre teléfonos.

**No protege contra:**

- **Un teléfono con root o un dispositivo comprometido:** los datos de la app no están cifrados en el teléfono.
- **LRCLIB:** si lo activas, el servicio ve título, artista, álbum, duración y tu dirección IP.
- **Audífonos y notificación:** cualquiera con el teléfono en la mano puede pausar o saltar.
- **Pérdida de datos:** sin copia de seguridad, desinstalar Rola borra tus listas y favoritas.

---

## Instalar (Android)

Versión **1.0.2**. Descarga `Rola-1.0.2.apk` del release [`v1.0.2`](https://github.com/MrX-zeta/rola/releases/tag/v1.0.2) y verifícala antes de instalar:

- SHA-256 del APK: `d16ba950f7d147c65c865d5895517569f076c73b9bca84c54998cacb96b864bb`
- Huella SHA-256 del certificado de firma: `c90439e5fc8e22039d5e27d39edf5c7f354e13392729fb41e3bf3a8730a305b1`

```powershell
Get-FileHash Rola-1.0.2.apk -Algorithm SHA256
apksigner verify --print-certs Rola-1.0.2.apk
```

Requiere **Android 11 o superior** y pesa unos 11 MB. Si tienes una versión de prueba instalada con otra firma, desinstálala primero (se perderán sus datos). Más detalles en [`docs/release/v1.0.2.md`](docs/release/v1.0.2.md).

---

## Desarrollo local

**Requisitos:**

- Android Studio compatible con AGP 9.5 (el proyecto usa Gradle 9.6 con su wrapper);
- JDK 17 o superior (sirve el que trae Android Studio);
- Android SDK 37.

```bash
git clone https://github.com/MrX-zeta/rola.git
cd rola
git checkout development
./gradlew :app:assembleDebug
```

**Variantes:** `debug` (para desarrollar), `perfil` (como `release` pero firmada con la llave de depuración, para medir fluidez) y `release`.

**Firmar una release:** crea en la raíz un `keystore.properties` (no se versiona) con las claves `storeFile`, `storePassword`, `keyAlias` y `keyPassword`, y corre `./gradlew :app:assembleRelease`. Sin ese archivo, `release` no se firma.

---

## Pruebas

- **Unitarias: 163** (JUnit: lógica de reproducción, búsqueda, letras y datos).
- **Instrumentadas (Compose, Room y dispositivo): 162**, en un emulador.
- **Maestro:** 3 flujos de interfaz en [`.maestro/`](.maestro) (`recorrido`, `reproducir` y `biblioteca-oculta`), sobre la versión `debug`.

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
maestro test .maestro/recorrido.yaml
```

- **Límites conocidos:** las animaciones se juzgan a mano en un teléfono real, porque el emulador dibuja por software; el cierre deslizando no se probó con TalkBack (se cierra con el botón de la barra).

---

## Cómo se construyó

- **Diseño en Figma.**
- **Una sesión de diseño (Claude)** mantiene el grafo de decisiones (`ai/context`) y escribe cada tarea (`ai/handoff`).
- **Claude Code** implementa cada tarea con especificaciones de [Spec Kit](https://github.com/github/spec-kit) (`specs/`) y pruebas.
- **Revisión humana** de lo marcado en [ai/handoff/revisiones-pendientes.md](ai/handoff/revisiones-pendientes.md).
- La identidad (símbolo, ícono, paleta) está en [docs/marca](docs/marca/README.md).

La IA asistió en el diseño y en el código. Las decisiones, la revisión y las pruebas en el teléfono son del autor.

---

## Estado

- **Versión 1.0.0:** biblioteca, reproducción, letras, widget, persistencia, búsqueda y movimiento terminados.
- **Versión 1.0.1:** bienvenida animada (abanico de carátulas, letra que avanza y wifi que se tacha).
- **Versión 1.0.2:** girar el teléfono no pierde nada y hay diseño en horizontal.
- **Fuera de alcance, a propósito:** streaming y servicios en línea, cuentas y sincronización en la nube, ecualizador y crossfade, edición de etiquetas, Android Auto / Chromecast / Wear OS y descargar música.

---

## Autor

- Brian Luis Ruiz Pérez

Proyecto personal, sin fines comerciales.

El aviso de privacidad y los términos y condiciones están dentro de la app, en Ajustes › Acerca de.

**Créditos:** letras de [LRCLIB](https://lrclib.net) y tipografías Geist, Geist Mono y Space Grotesk, con licencia SIL Open Font License 1.1 ([textos](docs/legal/licencias)). Las librerías de terceros y sus licencias aparecen dentro de la app, en Ajustes › Licencias.

**Licencia:** MIT. Ver [LICENSE](LICENSE).
