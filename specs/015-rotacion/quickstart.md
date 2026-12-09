# Guía de validación: Rotación del teléfono

## Preparación
- Emulador con canciones en `Music/` y la app de depuración instalada (`.\gradlew :app:installDebug`).
- Girar sin el sensor:
  ```
  adb shell settings put system accelerometer_rotation 0
  adb shell settings put system user_rotation 1   # horizontal
  adb shell settings put system user_rotation 0   # vertical
  ```

## Escenarios
1. Biblioteca → Álbumes → un álbum → girar: la píldora sigue en Biblioteca; tocarla vuelve a la raíz (FR-002).
2. ⋮ de una canción → girar: el menú sigue abierto (FR-003).
3. ⋮ → «Añadir a una lista» → girar: la hoja sigue; «Nueva lista» → girar → «Crear»: la canción queda en la lista nueva (FR-004).
4. Letras con `.lrc` sincronizado → arrastrar las líneas → girar antes de 4 s: no salta a la activa; a los 4 s vuelve a seguir (FR-005).
5. Inicio y Buscar con resultados → esperar la cascada → girar: sin cascada. Ir a otra pestaña y volver: hay cascada (FR-009).
6. Onboarding vista 1 → esperar el abanico → girar: abanico abierto sin animar (FR-009).
7. Música sonando → girar 10 veces: misma canción, la posición avanza (FR-008).
8. Horizontal: capturas de Reproduciendo, cola, letras, Biblioteca, Buscar, Ajustes y las tres vistas del onboarding (FR-011 a FR-015).

## Pruebas
```
.\gradlew :app:testDebugUnitTest
.\gradlew :app:connectedDebugAndroidTest
.\gradlew :app:lintDebug
```
