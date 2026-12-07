# Validación rápida: Letras

## Requisitos

- Emulador Pixel 7 Pro con música (al menos una canción de título y artista conocidos, con etiquetas reales).
- Un `.lrc` **inventado** con el nombre de una canción del emulador, copiado a `Download/` o `Music/` (`adb push`).

## Comandos

```powershell
.\gradlew :app:assembleDebug :app:assemblePerfil :app:testDebugUnitTest :app:lintDebug
.\gradlew :app:connectedDebugAndroidTest
```

## Recorridos

1. **Carpeta** — canción con `.lrc` → tocar carátula → hoja «Buscar letra» → «En el teléfono» → elegir la carpeta → Letras sincronizada; ±0.5 cambia «DESFASE»; cerrar app y volver: desfase igual.
2. **Sin permiso de carpeta** — revocar desde Ajustes del sistema → la letra sigue (guardada).
3. **LRCLIB apagado** — canción sin letra → «En internet» → Ajustes con la fila resaltada → encender → atrás → se busca una vez y se muestra.
4. **Sin red** — modo avión → «Buscar en internet» → aviso con «Reintentar»; la música no se corta. Con red: «Reintentar» trae la letra; modo avión otra vez: se ve igual.
5. **Cambiar letra** — letra con diferencia > 2 s → «Cambiar letra» → elegir otra → «Usar esta letra».
6. **Letras descargadas** — Ajustes → «Letras descargadas» → bote en una fila → «Deshacer»; «Borrar todas» → confirmar → vacío.
7. **Borrar canción** — borrar del dispositivo una canción con letra → ya no aparece en Letras descargadas.
8. **Reducir movimiento** — animaciones del sistema en 0 → sin desplazamientos animados; borde fijo en SCR-75.

## Resultado esperado

Ver [spec.md](spec.md) SC-001 a SC-007. Capturas `t09-*.png` en `ai/handoff/capturas/`.
