# Validación rápida: Onboarding animado

1. `.\gradlew :app:testDebugUnitTest --tests "*OnboardingAnimacionTest*"`: funciones puras.
2. `.\gradlew :app:connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.luis.rola.feature.onboarding.OnboardingTest"`: vista 2 con reloj, raya, reducir movimiento y navegación de siempre.
3. Emulador: desinstalar, instalar `debug`, abrir: mirar las tres vistas (Siguiente, deslizar despacio, volver).
4. Capturas del estado final (oscuro y claro) y `design-critique` contra 22:276, 22:323, 22:383 / 51:1848, 51:1895, 51:1955.
5. «Quitar animaciones» activado: las tres vistas en su estado final desde que aparecen.
