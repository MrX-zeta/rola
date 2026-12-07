# Tarea 15 · Onboarding animado y versión 1.0.1

**Estado:** esperando publicación de la 1.0.0
**Escrita:** 2026-12-06 · sesión de diseño
**Rama:** `development`. En worktree: actualízalo con `origin/development` antes de empezar y al final sube tu rama a `origin development`.
**Grafo:** 1.21.0 · **Spec Kit:** Parte B con `specs/014-onboarding-animado/`; las Partes A y C no llevan spec.
**Ponytail:** off del `/speckit-specify` al `/speckit-analyze` de la Parte B; full el resto. Detente y pide a Brian que lo cambie en cada vuelta.
**Dispositivo:** emulador; si el Redmi aparece en adb, instálale `perfil` para juzgar las animaciones.
**Skills:** `figma-design-to-code` antes de leer las pantallas; `animate` para construir cada animación (sus ejemplos son web: aplica sus decisiones con las APIs de Compose); `review-animations` sobre el diff de cada vista; `design-critique` comparando cada vista, en su estado final, con Figma. No uses `improve-animations`.

## Respuestas a la tarea 14
- **Aprobada.** La suma del APK coincide con la del README; no hay secretos ni APK rastreados.
- **README, «Estado»:** se queda sin línea de pendientes por ahora. Esta tarea la actualiza al final (Parte C).
- **Los dos hallazgos de Ponytail** se hacen aquí (Parte A).
- La compilación de `release` no es reproducible byte por byte: la versión 1.0.1 se publica tal cual salga de la compilación cuya suma pongas en los documentos; no recompiles después de calcularla.

## Paso 0 · Comprobación
- `git log --oneline -3` incluye `docs: sesión de diseño tarea 15`. Si no, detente.
- `git tag` incluye `v1.0.0`. Si no, **detente**: Brian aún no publicó la 1.0.0 y esta tarea sale como 1.0.1 después de ella. Avísalo en el reporte y no sigas.

---
## Parte A · Pendientes menores de la tarea 14 (Ponytail full)
1. **Prueba propia de la mini tarjeta** para el arreglo de `entrarTrasDeslizar` (que la carátula saliente no se dibuje cerca del centro tras confirmar el deslizamiento), con el reloj de pruebas, a los dos lados y con «reducir movimiento». Commit `test(player)`.
2. **Mensaje claro en Gradle:** si `keystore.properties` existe pero le falta una de `storeFile`, `storePassword`, `keyAlias` o `keyPassword`, el error debe decir cuál falta (sin imprimir ningún valor). No leas el archivo tú; escribe el código y pruébalo con un archivo temporal de prueba **fuera del repositorio** o con una función pura probada con texto de ejemplo. Commit `build(release)`.

---
## Parte B · Onboarding animado (DEC-28 `onboarding_animado`)
### Lectura obligatoria
- Grafo: DEC-28 (en especial `detalles.onboarding_animado`), DEC-18, INV-06 (reducir movimiento), INV-11.
- Figma (usa `figma-design-to-code`): Onboarding 1 · Bienvenida **22:276** (claro 51:1848), Onboarding 2 · Letras **22:323** (51:1895), Onboarding 3 · Sin conexión **22:383** (51:1955). **El estado final de cada animación debe ser idéntico al diseño.**
- Código: `feature/onboarding/OnboardingScreen.kt` y `OnboardingIllustrations.kt`; tokens en `core/designsystem/Motion.kt`.

### Pasos B1 a B5 (Ponytail off)
`/speckit-specify` con este texto:
> Las tres pantallas de bienvenida cobran vida mientras están a la vista. 1) En «Tu música, sin vueltas» las tres carátulas se abren en abanico y el botón de play aparece con un pequeño rebote; al deslizar entre pantallas, las carátulas se mueven a distinta velocidad. 2) En «Canta al ritmo» la letra avanza como en una canción real, línea por línea, y el cronómetro cuenta los segundos. 3) En «Funciona sin internet» el ícono de wifi se tacha dibujando la raya y luego aparece la tarjeta del interruptor, que queda apagado. Con «Quitar animaciones» cada pantalla se ve ya en su estado final.

`/speckit-clarify`: usa `onboarding_animado` de DEC-28 como propuesta y no preguntes lo que ya dice. Propuestas:
- **Cada vista anima solo mientras es la página actual** del pager (no la vecina que se ve a medias al deslizar); la entrada se repite cada vez que vuelve a ser la actual; los bucles (letra y cronómetro) se detienen al salir y no consumen nada fuera de pantalla.
- **Valores**, todos en `Motion.kt` con nombre (abanico: resorte con `dampingRatio` ≈ 0.6, laterales a ±8° y unos dp hacia afuera, ≈ 500 ms; paralaje: factores distintos por carátula, calcúlalos con el desplazamiento del pager leído al dibujar; letra: una línea cada ≈ 2.2 s, desplazamiento con resorte de ≈ 400 ms, opacidad 1, 0.6 y 0.35 según la distancia a la línea activa; cronómetro: de 1:24 en adelante, cada segundo, con fuente mono; wifi: círculo 0.9→1 en 200 ms, raya de ≈ 450 ms tras 150 ms, tarjeta del interruptor con subida de 12 dp y fundido de 250 ms).
- **Letra de ejemplo:** las cuatro líneas del diseño más tres o cuatro **inventadas por ti** (originales, en español, sin versos de canciones reales) para que el bucle no se note; al llegar a la última, la lista se funde y vuelve a la primera.
- **Raya del wifi:** dibuja el ícono de wifi y la raya como dos trazos separados (el recurso actual `wifi_off` es un solo dibujo): si hace falta, crea `ic_wifi_arcos` y dibuja la raya en un `Canvas` con el progreso animado; debe coincidir con el ícono de Figma en el estado final. Sin librerías de animación nuevas.
- **Reducir movimiento:** sin abanico, paralaje, bucles ni raya animada; cada vista en su estado final (la raya ya dibujada, la letra en la línea resaltada del diseño, el cronómetro en 1:24 fijo).
- **Accesibilidad:** el texto de las pantallas no cambia; la letra animada y el cronómetro son decorativos (sin descripción para TalkBack) y no deben anunciar cambios cada segundo.
- **Rendimiento:** valores animados leídos al dibujar (`graphicsLayer`, `drawBehind`); las filas de la letra no recomponen toda la pantalla cada 2 s.

`/speckit-plan`, `/speckit-tasks`, `/speckit-analyze`. Commit `docs(spec): 014 onboarding animado`. Detente y pide a Brian que pase Ponytail a **full**.

### Paso B6 · `/speckit-implement` (Ponytail full)
Un commit por vista, `review-animations` antes de cada uno:
1. `feat(onboarding)`: **Bienvenida** (abanico y paralaje).
2. `feat(onboarding)`: **Letras** (línea activa y cronómetro).
3. `feat(onboarding)`: **Sin conexión** (raya del wifi y tarjeta).
- **Pruebas:** JUnit de las funciones puras (línea activa según el tiempo, texto del cronómetro, opacidad por distancia, progreso del abanico); Compose con el reloj de pruebas: la vista 2 cambia de línea con el tiempo y se detiene al dejar de ser la actual, la raya del wifi llega a su estado final, y con «reducir movimiento» las tres están en su estado final desde el primer cuadro.
- **No rompas** «Omitir», «Siguiente», «Empezar», el deslizar horizontal entre vistas ni el paso a Permisos (DEC-18).
- `design-critique` de las tres vistas, oscuras y claras, en estado final contra Figma.
- Capturas: `t15-onboarding-1.png`, `t15-onboarding-2.png`, `t15-onboarding-3.png` (estado final; las animaciones las juzga Brian en el teléfono).

---
## Parte C · Versión 1.0.1 (Ponytail full)
- `versionName = "1.0.1"`, `versionCode = 2`.
- `./gradlew :app:assembleRelease`; copia a `Rola-1.0.1.apk` como la 1.0.0; verifica firma, que no sea depurable y calcula la **suma SHA-256** y la huella del certificado (debe ser la misma de la 1.0.0: `c90439e5…a305b1`; si es otra, **detente y avisa**).
- `docs/release/v1.0.1.md` (notas: onboarding animado, arreglo del deslizar de la carátula ya incluido en 1.0.0 no se repite; di solo lo nuevo), sección «Instalar» del README con la versión, suma y enlace del release `v1.0.1`, y una línea nueva en «Estado» si hay algo real que decir. Actualiza `ai/handoff/release/` si cambias algo ahí.
- Pasada corta en el emulador con la versión firmada: onboarding completo (desinstala antes para que aparezca), reproducir, widget.
- Commits: `build(release): versión 1.0.1`, `docs: notas de la versión 1.0.1`.
- **No mezcles en `main`, no crees etiquetas ni publiques.** Deja en el reporte los comandos para Brian (mismos que la 1.0.0 con `v1.0.1`, `Rola-1.0.1.apk` y `docs/release/v1.0.1.md`) y recuérdale **no recompilar** antes de publicar.

---
## Paso final · Comprobaciones y reporte
- `./gradlew :app:assembleDebug :app:assemblePerfil :app:assembleRelease :app:testDebugUnitTest :app:lintDebug` y todas las pruebas de Compose tras el último cambio (si el emulador se cae por falta de espacio, dilo y córrelas por partes).
- `/ponytail:ponytail-review`, `git log` sin autoría de IA, push a `origin development`. Reporte con valores finales por animación, suma y huella, comandos para Brian y estado «esperando revisión».
