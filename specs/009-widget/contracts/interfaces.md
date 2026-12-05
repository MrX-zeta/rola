# Interfaces: Widget

Interfaces internas y con el sistema. Ninguna sale del teléfono (INV-01).

## Con el sistema (manifiesto)

- `<receiver android:name=".feature.widget.RolaWidgetReceiver" android:exported="true">` con `android.appwidget.action.APPWIDGET_UPDATE` y `<meta-data android:name="android.appwidget.provider" android:resource="@xml/rola_widget_info" />`.
- `res/xml/rola_widget_info.xml`: ver [research.md](research.md) §9.

## Órdenes del widget a la reproducción

`actionRunCallback<WidgetControl>(parametro orden)` con `orden ∈ {PREVIOUS, TOGGLE, NEXT}`:

| Orden | Llamada a la sesión |
|---|---|
| `PREVIOUS` | `seekToPrevious()` |
| `TOGGLE` | si suena `pause()`; si no, `prepare()` si hace falta y `play()` |
| `NEXT` | `seekToNext()` |

Antes de mandarla espera `sessionExtras[EXTRA_LISTO] == true` (como `PlayerConnection`). Sin permiso de música no se manda nada: el widget ya muestra `Empty`, que abre la app.

## Estado que publica el servicio

```kotlin
data class NowPlaying(val mediaId: Long, val isPlaying: Boolean)
AppContainer.nowPlaying: MutableStateFlow<NowPlaying?>
```

## Funciones puras (JUnit)

```kotlin
fun widgetState(now: NowPlaying?, savedId: Long?, songs: List<Song>, hasPermission: Boolean): WidgetState
fun addWidgetAction(hasWidget: Boolean, pinSupported: Boolean): AddWidgetAction
```

## Ajustes

`SettingsScreen` suma: `hasWidget: Boolean`, `onAddWidget: () -> Unit`; la hoja de pasos vive en `feature/settings` (`WidgetStepsSheet(onDismiss)`), abierta por la ruta de Ajustes en `STEPS` o desde «Ver pasos» del aviso.
