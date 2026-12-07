# Guía de comprobación: Borrar historial y tope

## Requisitos
- Emulador con música de prueba escaneada y algunas canciones escuchadas (≥ 30 s cada una), para que Inicio muestre «Escuchado hace poco».

## Automáticas
```
.\gradlew :app:testDebugUnitTest
.\gradlew :app:connectedDebugAndroidTest   # solo el emulador: $env:ANDROID_SERIAL='emulator-5554'
```
- `RolaDatabaseTest`: 5 001 reproducciones dejan 5 000 y se va la más vieja; borrar deja la tabla vacía; restaurar devuelve las mismas filas.
- `SettingsScreenTest`: la fila «Borrar historial» está tras «Carpeta de letras» y al tocarla llama a su acción.

## A mano
1. Ajustes › BIBLIOTECA › «Borrar historial»: aparece «Historial borrado» con «Deshacer». Inicio se ve como la primera vez (SCR-11).
2. Repetir y pulsar «Deshacer»: Inicio vuelve a mostrar «Escuchado hace poco» y «Tu más escuchada» igual que antes.
3. Repetir y dejar que el aviso se cierre: no hay forma de recuperarlo.
4. Escuchar una canción ≥ 30 s: vuelve a aparecer en Inicio.
5. Con el historial vacío, tocar la fila: sale el mismo aviso.
6. Favoritas, listas, cola y letras siguen igual; la música no se detiene.
7. Oscuro y claro contra Figma 117:3520 / 117:3532 (`design-critique`).
