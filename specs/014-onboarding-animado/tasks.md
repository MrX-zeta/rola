# Tareas: Onboarding animado

**Entrada**: [plan.md](plan.md), [spec.md](spec.md), [research.md](research.md), [data-model.md](data-model.md), [quickstart.md](quickstart.md)
**Pruebas**: las pide la tarea 15 (JUnit de funciones puras; Compose con el reloj de pruebas).
**Commits**: uno por vista (US1, US2, US3), con `review-animations` antes de cada uno. US4 (reducir movimiento) va dentro de cada vista y se prueba en conjunto al final.

## Fase 1 · Preparación

- [ ] T001 Agregar a `RolaMotion` en `app/src/main/java/com/luis/rola/core/designsystem/Motion.kt` un bloque «Onboarding (DEC-28 `onboarding_animado`)» con: `ABANICO_REBOTE = 0.6f`, `ABANICO_RIGIDEZ = 200f`, `ABANICO_GIRO = 10f` (Figma; DEC-28 dice 8, ver spec), `ABANICO_FRENTE_DESDE = 0.94f`, `PLAY_REBOTE = 0.5f`, `PLAY_RIGIDEZ = 400f`, `PLAY_RETRASO = 250`, `PARALAJE = floatArrayOf(0.10f, 0.20f, 0.30f)`, `LETRA_LINEA = 2_200L`, `LETRA_REBOTE = 0.85f`, `LETRA_RIGIDEZ = 200f`, `LETRA_FUNDIDO = 250`, `LETRA_ANTERIOR = 0.6f`, `LETRA_LEJANA = 0.4f`, `CRONO_INICIO = 84`, `WIFI_CIRCULO = 200`, `WIFI_CIRCULO_DESDE = 0.9f`, `WIFI_RAYA_RETRASO = 150`, `WIFI_RAYA = 450`, `WIFI_TARJETA = 250`, `WIFI_TARJETA_SUBIDA_DP = 12`.

## Fase 2 · Base (bloquea las vistas)

- [ ] T002 Crear `app/src/main/java/com/luis/rola/feature/onboarding/OnboardingAnimacion.kt` con funciones puras: `siguienteLinea(i, total)` (de la última vuelve a 1), `textoCrono(segundos)` (`m:ss`), `opacidadLinea(distancia)` (0 → 1 en primario; +1 → 1; −1 → `LETRA_ANTERIOR`; resto → `LETRA_LEJANA`), `poseAbanico(p)` (giro `ABANICO_GIRO · p`, desplazamiento hacia el centro `(1 − p) · 71 dp`, escala del frente `0.94 + 0.06 · p`); y llaves de semántica de prueba `LineaActiva`, `Segundos`, `ProgresoRaya`, `ProgresoAbanico`.
- [ ] T003 [P] Crear `app/src/test/java/com/luis/rola/feature/onboarding/OnboardingAnimacionTest.kt` con JUnit de las cuatro funciones (bordes: última línea, 59 → 60 s, distancias −2…+3, p = 0, 1 y > 1).
- [ ] T004 En `app/src/main/java/com/luis/rola/feature/onboarding/OnboardingScreen.kt`, pasar a cada ilustración `activa = pager.settledPage == pagina && app a la vista` (ciclo de vida al menos `STARTED`, leído con `currentStateAsState()` de `lifecycle-runtime-compose`, ya instalada), para que los bucles de la letra y el cronómetro se detengan también en segundo plano, y una lectura diferida del desplazamiento de la página; quitar la entrada al primer cuadro de la vista 1 (la reemplaza el abanico) sin tocar el fundido/escala de la ilustración al deslizar ni la versión de reducir movimiento.

## Fase 3 · US1 Bienvenida (P1) 🎯

**Prueba independiente**: desinstalar, abrir y mirar la vista 1; deslizar despacio y volver.

- [ ] T005 [US1] En `OnboardingIllustrations.kt`, `PortadasEnAbanico(activa, desplazamiento)`: `Animatable` de progreso con `spring(ABANICO_REBOTE, ABANICO_RIGIDEZ)` en `LaunchedEffect(activa)` (empieza en 0 al activarse); laterales y frente leen `poseAbanico` en `graphicsLayer` (sin `Modifier.rotate` fijo); en `p = 1` la pose es la de Figma 22:301 (offsets y ±10° actuales).
- [ ] T006 [US1] Botón reproducir: `Animatable` de escala con `spring(PLAY_REBOTE, PLAY_RIGIDEZ)` lanzado a `PLAY_RETRASO` ms.
- [ ] T007 [US1] Paralaje: cada carátula suma `translationX = −d · PARALAJE[k] · ancho` (el botón sigue a la del frente); con reducir movimiento, nada.
- [ ] T008 [US1] Reducir movimiento: progresos en 1 y sin efecto. Exponer `ProgresoAbanico`.
- [ ] T009 [US1] Skill `review-animations` sobre el diff; commit `feat(onboarding): la bienvenida abre las carátulas en abanico`.

## Fase 4 · US2 Letras (P1)

**Prueba independiente**: quedarse 20 s en la vista 2.

- [ ] T010 [P] [US2] Agregar a `app/src/main/res/values/strings.xml` `ejemplo_letra_5…8`: «late la luz en la ventana», «nadie se quiere ir», «la noche apenas comienza», «y seguimos aquí».
- [ ] T011 [US2] En `TarjetaDeLetra(activa)`: índice `i` (inicio 1) que avanza con `siguienteLinea` cada `LETRA_LINEA` ms en `LaunchedEffect(activa)`; al volver de la última, fundido `LETRA_FUNDIDO` de la ventana, `i = 1`, fundido de vuelta.
- [ ] T012 [US2] Ventana de alto fijo (tres líneas `titleLarge` + una `headlineSmall` de dos renglones + 3 × 10 dp) con recorte; la columna se desplaza con `spring(LETRA_REBOTE, LETRA_RIGIDEZ)` hasta que la línea `i − 1` quede arriba, leído en `graphicsLayer`. Color: activa `primary` y `headlineSmall`; las demás `onSurfaceVariant` con `opacidadLinea`.
- [ ] T013 [US2] Cronómetro: segundos desde `CRONO_INICIO`, +1 cada segundo mientras `activa`; `textoCrono` en `timeSmall`. En su propio composable para no recomponer la tarjeta.
- [ ] T014 [US2] Reducir movimiento: `i = 1`, 84 s, sin efectos. Exponer `LineaActiva` y `Segundos` dentro de `clearAndSetSemantics`.
- [ ] T015 [US2] Prueba Compose en `app/src/androidTest/java/com/luis/rola/feature/onboarding/OnboardingTest.kt`: en la vista 2 con `autoAdvance = false`, la línea pasa de 1 a 2 tras 2.2 s; tras 10 s `LineaActiva` = 5 y `Segundos` = 94 (SC-002); al pasar de la última línea vuelve a la 1; al ir a la vista 3 ya no cambian.
- [ ] T016 [US2] `review-animations`; commit `feat(onboarding): la letra avanza y el cronómetro cuenta`.

## Fase 5 · US3 Sin conexión (P2)

**Prueba independiente**: llegar a la vista 3 con «Siguiente».

- [ ] T017 [US3] En `SinConexion(activa)`: secuencia en `LaunchedEffect(activa)`: círculo `WIFI_CIRCULO_DESDE → 1` en `WIFI_CIRCULO`; espera `WIFI_RAYA_RETRASO`; raya `0 → 1` en `WIFI_RAYA` con `EaseInOut`; tarjeta `0 → 1` en `WIFI_TARJETA` con `EaseOut`, subida `WIFI_TARJETA_SUBIDA_DP` y fundido.
- [ ] T018 [US3] La raya (gruesa del color del círculo y fina) se dibuja de `a` a `lerp(a, b, p)`; en 1 es idéntica a hoy. Interruptor apagado.
- [ ] T019 [US3] Reducir movimiento: todo en 1, sin efecto. Exponer `ProgresoRaya`.
- [ ] T020 [US3] Prueba Compose: al llegar a la vista 3 la raya llega a 1 en < 1.2 s.
- [ ] T021 [US3] `review-animations`; commit `feat(onboarding): el wifi se tacha y aparece el interruptor`.

## Fase 6 · US4 Reducir movimiento (P1)

- [ ] T022 [US4] Prueba Compose: con `LocalReduceMotion = true` y `autoAdvance = false`, en el primer cuadro de cada vista `ProgresoAbanico = 1`, `LineaActiva = 1`, `Segundos = 84`, `ProgresoRaya = 1`; tras 10 s la letra y los segundos siguen igual.

## Fase 7 · Cierre

- [ ] T023 Correr `OnboardingTest` completo (las pruebas viejas de Siguiente/Omitir/Empezar/reducir siguen pasando) y `testDebugUnitTest`.
- [ ] T024 Emulador: capturas del estado final de las tres vistas en oscuro y claro; `design-critique` contra 22:276, 22:323, 22:383 / 51:1848, 51:1895, 51:1955; guardar `ai/handoff/capturas/t15-onboarding-{1,2,3}.png`.

## Dependencias
T001 → T002 → T004 → US1, US2, US3 (independientes entre sí; mismo archivo, así que en serie) → T022 → T023 → T024. T003 y T010 en paralelo.

## Estrategia
US1 primero (lo primero que se ve); cada vista se cierra con su commit y su revisión de movimiento.
