# Validación rápida: Widget

## Requisitos

- Emulador (Pixel) y, si aparece en adb, el Redmi con HyperOS («Instalar vía USB» activo).
- Canciones de prueba en el teléfono y permiso de música dado.

## Construir y probar

```powershell
.\gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew :app:connectedDebugAndroidTest
```

- JUnit: `WidgetStateTest` (los cuatro casos de [data-model.md](data-model.md)) y `AddWidgetActionTest` (tres casos).
- Compose: fila «Agregar widget» (subtítulo con y sin widget, palomita, toque) y hoja de pasos.

## A mano (cada punto con captura)

1. Ajustes → «Agregar widget» → confirmar en el sistema → aparece el widget; aviso «Confirma en tu inicio» con «Ver pasos». Volver a Ajustes: «Ya está en tu inicio» con palomita; tocar → aviso.
2. Con música sonando: carátula, título, artista y «Pausar». Pausar, reproducir, siguiente y anterior desde el inicio. → `t10-widget.png`.
3. Quitar Rola de recientes con música sonando: los tres botones siguen respondiendo.
4. Pausar, cerrar Rola, reiniciar el emulador: el widget muestra la última canción; «Reproducir» la reanuda en el minuto guardado.
5. Borrar los datos de la app: el widget dice «Elige una canción» y abre Rola. → `t10-widget-sin-nada.png`.
6. Tema claro en Ajustes → el widget cambia. → `t10-widget-claro.png`.
7. Quitar el widget y volver a agregarlo; en el Redmi, si no aparece nada, «Ver pasos». → `t10-pasos-widget.png`, `t10-ajustes-widget.png`.
8. Anotar el launcher usado en cada dispositivo.

## Sin red

El widget no abre ninguna conexión (SC-005): nada en el código del widget toca la red.
