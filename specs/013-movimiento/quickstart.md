# Validación: Movimiento

## Compilar y probar
```
.\gradlew :app:assembleDebug :app:assemblePerfil :app:testDebugUnitTest :app:lintDebug
.\gradlew :app:connectedDebugAndroidTest
```

## A mano (compilación `perfil`, emulador con 2 000 canciones o Redmi)
1. Inicio → Biblioteca: cascada pausada; cambiar de chip no la repite.
2. Chips Listas ↔ Canciones en ambos sentidos: fundido con desplazamiento hacia el chip nuevo; cada uno conserva su posición.
3. Reproducir: barras en la fila actual de Biblioteca, lista, Favoritas, álbum, artista, Buscar y la cola; en pausa, quietas.
4. Reproduciendo abierta: «siguiente» varias veces; carátula, textos y colores se funden. Abrir y cerrar desde la tarjeta y con el dedo.
5. Reproducir/pausa, repetir (tres estados) y aleatorio: hundimiento, pulso, «1».
6. Corazón: marcar y desmarcar.
7. Quitar de la cola y «Deshacer»; quitar de una lista y «Deshacer»; quitar una letra descargada.
8. Abrir una lista, un álbum y un artista y volver.
9. Repetir 1–8 con «Quitar animaciones» activado: nada se desplaza ni escala.
10. `adb shell dumpsys gfxinfo com.luis.rola` tras desplazar Biblioteca con la canción actual visible: anotar cuadros lentos.
