# Guía de comprobación: Reanudar con la app cerrada

## Automáticas
`.\gradlew :app:testDebugUnitTest` — `keepExisting`: con una canción borrada y sin ninguna existente.

## A mano (emulador, `$env:ANDROID_SERIAL='emulator-5554'`)
1. Reproducir una cola con aleatorio y repetir, avanzar a un minuto conocido, pausar y esperar 5 s.
2. Deslizar Rola de recientes (o `adb shell am stop-app com.luis.rola`).
3. `adb shell input keyevent KEYCODE_MEDIA_PLAY`: suena la misma canción desde ese minuto; al abrir la app, la cola, aleatorio, repetir y origen son los de antes.
4. Abrir y cerrar la app 10 veces con cola guardada: nunca suena sola.
5. Borrar los datos de la app y repetir el paso 3: no suena nada y no hay cierre.
6. Con la app cerrada, el play del widget sigue funcionando.
