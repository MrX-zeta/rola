# Plan de implementación: Rotación del teléfono

**Carpeta**: `specs/015-rotacion` | **Fecha**: 2026-12-09 | **Spec**: [spec.md](spec.md)

## Resumen
Dos frentes, en commits separados (detalle y alternativas en [research.md](research.md)):

1. **Que la UI sobreviva (Parte B)**. Solo se tocan los estados que la auditoría encontró perdidos; lo que ya se conserva no cambia.
   - Pestaña dueña: antes del primer destino la ruta es `null` y se tomaba como Inicio; ahora `null` no actualiza la pestaña guardada.
   - Menús ⋮ (`SongMenu`, álbum, artista, lista): `rememberSaveable`.
   - Hoja «Añadir a una lista» (`eligiendo`) y destino de «Nueva lista» (`paraAgregar`): `rememberSaveable` con un `Saver` de `ParaLista`.
   - Letras: `siguiendo` con `rememberSaveable`; si vuelve «sin seguir», la cuenta de 4 s arranca de nuevo.
   - Entradas animadas (cascada de Inicio y Buscar; vistas 1 y 3 del onboarding): una marca «entrada mostrada» que guarda **en qué actividad** se mostró. Tras el giro la actividad es otra: la entrada salta a su final. Al salir y volver con la misma actividad, se repite como hoy. Biblioteca ya tenía su marca (`desplegada`) y no cambia.
2. **Diseño horizontal (Parte C)**. Un único criterio, `enHorizontal()` (orientación horizontal de la configuración), en `core/designsystem`.
   - Raíz: márgenes laterales de `safeDrawing` (barras del sistema laterales y recorte de cámara), consumidos para que nadie los sume dos veces.
   - Barra inferior: mini tarjeta y píldora **en una sola fila** (tarjeta a la izquierda, píldora a la derecha); el alto total baja de ≈ 140 dp a ≈ 76 dp. La capa de Reproduciendo ya crece desde los límites medidos de la tarjeta, sea cual sea su lugar.
   - Reproduciendo: `Row` con la carátula cuadrada (alto disponible) a la izquierda y, a la derecha, cerrar + origen, título y «Añadir a una lista», barra, controles y temporizador/cola.
   - Letras: líneas a la izquierda (llenan el resto del ancho) y una columna derecha con chips, desfase, barra y reproducir/pausa. Cola: sin cambios (ya llena el ancho).
   - Biblioteca y Buscar: el título va en la misma fila que los chips o el campo, para ganar alto. Abecedario: si no caben 27 letras de 17 dp, cada letra mide lo que quepa y las intermedias se dibujan como punto; tocar y arrastrar siguen saltando a la letra que toca.
   - Onboarding: cada página es `Row(ilustración, texto)` y el indicador con el botón van en una fila abajo. Permiso: `Row(título y cuerpo, tarjeta + nota + botón)`, con scroll si no cabe.
   - Inicio, álbum, artista, lista, Ajustes y sus hijas: reutilizan su diseño; el relleno inferior ya es el alto medido de la barra.

## Contexto técnico
- **Lenguaje**: Kotlin, Compose (BOM del proyecto), Material 3, Navigation Compose, Media3.
- **Dependencias nuevas**: ninguna. `rememberSaveable`, `Saver`, `WindowInsets`, `LocalConfiguration`, `LocalContext`.
- **Almacenamiento**: sin cambios. Lo conservable vive en el estado guardado de la actividad (Bundle).
- **Pruebas**:
  - JUnit: `Saver` de `ParaLista` (ida y vuelta, `null` no se guarda); lógica de la marca «entrada mostrada» (misma actividad → repetir; otra → no; marcar).
  - Compose con `ActivityScenario.recreate()` sobre `MainActivity` (como `SettingsNavigationTest`): pestaña en una hija de Biblioteca, texto de Buscar, hoja abierta (temporizador o añadir a lista), cola abierta, letras abiertas, y que la reproducción no se reinicia (mismo `mediaItemIndex`, posición que avanza). Página del onboarding con `createAndroidComposeRule<ComponentActivity>` + `recreate` + volver a poner el contenido.
  - Capturas en el emulador (horizontal, oscuro; Reproduciendo y Biblioteca también en claro).
- **Plataforma**: minSdk 30; teléfono de 411 × 891 dp (emulador) y Redmi.
- **Rendimiento**: nada nuevo se anima; las ramas horizontales solo cambian el acomodo.

## Revisión de la constitución
| Artículo | Cómo se cumple | Estado |
|---|---|---|
| I. El grafo manda | DEC-38 dicta qué se conserva y el diseño horizontal; DEC-28 y DEC-36 no cambian. | ✅ |
| II. Sin conexión | Sin red. | ✅ |
| III. Datos del usuario | No toca archivos; el borrado sigue con el aviso del sistema. | ✅ |
| IV. Tokens | Espacios y formas de `RolaSpacing`/`MaterialTheme`; sin hex. | ✅ |
| V. Retroalimentación | Sin operaciones nuevas. | ✅ |
| VI. Accesibilidad | Objetivos de 48 dp en la barra compacta; abecedario igual para TalkBack (acciones por letra); reducir movimiento: sin entradas. | ✅ |
| VII. La reproducción no se interrumpe | La música vive en el servicio; prueba de que el giro no la reinicia. | ✅ |
| VIII. Arquitectura | Estado de pantalla en la UI (`rememberSaveable`); nada nuevo en los ViewModel. | ✅ |
| IX. Pruebas | JUnit y Compose de arriba. | ✅ |
| X. Código mínimo | Solo lo encontrado en la auditoría; una función para la orientación. | ✅ |
| XI. Forma de trabajo | Commits atómicos en español. | ✅ |

## Estructura que se toca
```
app/src/main/java/com/luis/rola/
  MainActivity.kt                         márgenes laterales de safeDrawing
  core/designsystem/Horizontal.kt         enHorizontal() y la marca «entrada mostrada» (nuevo)
  navigation/RolaNavHost.kt               pestaña dueña, eligiendo/paraAgregar, barra en una fila
  feature/library/{Cascada,SongMenu,AlbumScreen,AlphabetBar,LibraryScreen}.kt
  feature/playlists/PlaylistsTab.kt
  feature/lyrics/LyricsScreen.kt          siguiendo + horizontal
  feature/player/NowPlayingScreen.kt      horizontal
  feature/search/SearchScreen.kt          título en fila (horizontal)
  feature/onboarding/{OnboardingScreen,OnboardingIllustrations,PermissionScreen}.kt
app/src/test/.../                         JUnit nuevas
app/src/androidTest/.../RotacionTest.kt   Compose con recreate (nuevo)
```

## Seguimiento de complejidad
Sin violaciones.
