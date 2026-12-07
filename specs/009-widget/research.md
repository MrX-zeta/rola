# Investigación: Widget

**Fecha**: 2026-12-05 · **Spec**: [spec.md](spec.md)

## 1. Biblioteca del widget

- **Decisión**: `androidx.glance:glance-appwidget` **1.2.0** (última estable en Google Maven el 2026-12-05; 1.3.0 sigue en alpha). Sin `glance-material3`.
- **Por qué**: TEC-GLANCE está decidido y la tarea lo pide; ya figura en Licencias («Room, DataStore y Glance»). Los colores se arman con `ColorProvider` desde los tokens del tema, así que `glance-material3` no hace falta.
- **Alternativas**: `RemoteViews` a mano (más código y XML, contra TEC-GLANCE); `glance-material3` (solo da `ColorProviders` a partir de un `ColorScheme`, cosa que se resuelve en pocas líneas).

## 2. Cómo llegan las órdenes a la reproducción

- **Decisión**: cada botón usa `actionRunCallback` de Glance. La acción conecta un `MediaController` a `PlaybackService` (el mismo `SessionToken` que `PlayerConnection`), espera a que la sesión diga que terminó de restaurar (`EXTRA_LISTO` en `sessionExtras`, igual que la interfaz, FR-027 de la tarea 07), manda `play`/`pause`/`seekToNext`/`seekToPrevious` y suelta el controlador.
- **Por qué**: el widget no tiene reproductor propio (Paso B3). Conectar el controlador arranca el servicio si no estaba; el servicio ya restaura la cola guardada en pausa (DEC-31), así que «Reproducir» desde el estado 2 reanuda donde se quedó sin código extra. Las órdenes se comportan como las de la app (FR-021) porque pasan por la misma sesión.
- **Primer plano**: desde Android 12, iniciar un servicio en primer plano desde segundo plano está prohibido salvo excepciones; tocar un widget de la app es una de ellas. Media3 pone el servicio en primer plano al empezar a sonar. **Riesgo**: se verifica a mano con la app cerrada, en el emulador y en el Redmi (HyperOS).
- **Alternativas**: `MediaButtonReceiver` de Media3 con `onPlaybackResumption` (es la vía «oficial» de reanudar, pero duplica la restauración que ya hace `PlaybackService.restaurar()` y compite con ella); intents propios al servicio (habría que copiar la lógica de los controles).

## 3. De dónde saca el widget lo que muestra

- **Decisión**: `AppContainer` suma `nowPlaying: MutableStateFlow<NowPlaying?>` (id de la canción e `isPlaying`). Lo escribe `PlaybackService` en sus eventos y lo pone en `null` al destruirse. El widget, al dibujarse, usa `nowPlaying`; si es `null`, la canción guardada (`PlaybackStore.load()`, índice actual de la cola). Los datos de la canción salen de `container.songs` (MediaStore). Sin permiso de música, estado «sin nada» que abre la app (FR-013).
- **Por qué**: una sola fuente para «qué suena» sin consultar al servicio desde el widget. Tras un reinicio no hay servicio y el respaldo es lo guardado (FR-011).
- **Lógica pura**: `widgetState(nowPlaying, savedId, songs, hasPermission)` → `WidgetState` con pruebas JUnit.

## 4. Cuándo se actualiza

- **Decisión**: `RolaApp` observa `combine(nowPlaying, preferences.theme)` con `distinctUntilChanged()` y llama a `RolaWidget().updateAll(context)`. Sin `updatePeriodMillis` (0): nada por reloj (FR-030).
- **Por qué**: los cambios de canción, estado y tema ocurren en el proceso de la app, que es donde vive este observador. `updateAll` con el widget sin instancias no hace nada.
- **Alternativas**: recolectar flujos dentro de `provideContent` (la sesión de Glance se cierra sola a los ~45 s y deja de escuchar); `WorkManager` (dependencia nueva).

## 5. Carátula

- **Decisión**: Coil (instalado) con el `SongCoverFetcher` existente: `ImageRequest` de la `Song` al tamaño real (104 dp en píxeles, FR-031) con `RoundedCornersTransformation` de 20 dp, convertido a `Bitmap` para `ImageProvider`. Si falla o no hay, `ic_music_note` sobre el color de superficie, como `Cover` en la app (FR-014).
- **Por qué**: `cornerRadius` de Glance solo recorta desde Android 12; recortar el bitmap da esquinas redondeadas también en Android 11 (minSdk 30).

## 6. Tema y colores

- **Decisión**: `preferences.theme`: OSCURO → colores de `RolaDarkColors`; CLARO → `RolaLightColors`; SISTEMA → `ColorProvider(day = claro, night = oscuro)`. Tarjeta `surfaceContainer`, título `onSurface`, artista `onSurfaceVariant`, botón principal `RolaColors.accent`/`onAccent`, íconos secundarios `onSurface`, símbolo de Rola `accent`. Ningún hex fuera de `core/designsystem` (INV-04).
- **Tipografía**: Glance no puede usar la fuente Geist en un widget; se usa la del sistema con los mismos tamaños y pesos (16 sp seminegrita, 13 sp regular). Se anota como diferencia con Figma.

## 7. Agregar desde Ajustes

- **Decisión**: `AppWidgetManager.isRequestPinAppWidgetSupported()`; si no, hoja de pasos directo. Si sí: `requestPinAppWidget(ComponentName(receiver), null, null)` y aviso «Confirma en tu inicio» con «Ver pasos» (aclaración 3). «Ya está en tu inicio» si `getAppWidgetIds(receiver)` no está vacío (aclaración 2). La fila se recalcula en cada `ON_RESUME` (FR-044).
- **Lógica pura**: `addWidgetAction(hasWidget, pinSupported)` → `ALREADY` / `STEPS` / `PIN`, con JUnit.

## 8. Abrir la app

- **Decisión**: `actionStartActivity<MainActivity>()` en la carátula, el título y, en el estado «sin nada», toda la tarjeta. `MainActivity` es `singleTop`: si la tarea existe vuelve como estaba (aclaración 1).

## 9. Tamaño y metadatos

- **Decisión**: `res/xml/rola_widget_info.xml` con `targetCellWidth` 4, `targetCellHeight` 2, `minWidth` 250 dp, `minHeight` 110 dp, `minResizeWidth` 180 dp (≈3 celdas), `resizeMode="horizontal"`, `updatePeriodMillis="0"`, descripción en español. Sin vista previa propia en el selector (sale el ícono de la app); se anota.

## 10. Accesibilidad

- **Decisión**: botones en cajas de 48 dp (el principal 52 dp, como Figma) con `contentDescription` «Anterior», «Reproducir»/«Pausar», «Siguiente»; la zona de carátula y título describe «título, artista». Textos en `sp` (siguen el tamaño de letra del sistema) con `maxLines = 1`.
