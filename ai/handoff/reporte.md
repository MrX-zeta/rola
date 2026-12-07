# Reporte · Tarea 15 · Onboarding animado y versión 1.0.1

**Estado:** esperando revisión · **Rama:** `development`

## Paso 0
- Hice el commit `docs: sesión de diseño tarea 15` (`8977d4d`), con permiso de Brian. La etiqueta `v1.0.0` ya existía.

## Parte A
- **Prueba de la mini tarjeta** (`1d2fb57`): hay 4 pruebas en `MiniPlayerTest`: a la izquierda y a la derecha, con y sin «reducir movimiento». Revisan cuadro a cuadro el píxel del centro: si la carátula que sale ya se fue, no puede volver al centro antes de que cambie la canción. Hice una prueba de mutación: con el arreglo de la tarea 14 deshecho, las 4 fallan.
- **Mensaje de Gradle cuando falta un dato de firma** (`d48b148`): ahora dice `keystore.properties: falta keyAlias, keyPassword`. El mensaje nombra solo las claves que faltan, nunca un valor. Agregué la opción `-Prola.firma=<ruta>` para probar el mensaje con un archivo de ejemplo fuera del repositorio. No estaba pedida: si no conviene, se quita (son 2 líneas).

## Parte B · Onboarding animado
- **Spec Kit:** `specs/014-onboarding-animado` (spec, clarify, plan, tasks y analyze; U1 y C1 aplicadas con permiso de Brian).
- **Commits:** uno por vista: `ff7216c`, `96904f3` y `2e6848f`. Después vino `5b87b83` con las tareas y las capturas.
- **Cómo se reproduce:** cada vista se anima solo si es la página asentada del pager y la app está a la vista (≥ STARTED). Al salir, vuelve a su inicio y empieza de nuevo cuando regresas. Las lecturas van en `graphicsLayer` o en la colocación, nunca en la composición.
- **Valores finales** (todos en `RolaMotion`, `core/designsystem/Motion.kt`):

| Vista | Qué | Valor |
|---|---|---|
| 1 · Abanico | carátulas laterales | resorte con rebote 0.6 y rigidez 200; giran ±10° y salen de detrás de la del frente (−71 dp hacia el centro) |
| 1 | carátula del frente | escala de 0.94 a 1 con el mismo resorte |
| 1 | botón de play | entra 250 ms después; escala de 0.5 a 1 con rebote 0.5 y rigidez 400 |
| 1 | paralaje al deslizar | 0.10 / 0.20 / 0.30 del desplazamiento, según la capa |
| 2 · Letra | avance | una línea cada 2.2 s, con resorte de rebote 0.85 y rigidez 200; al llegar al final, fundido de 250 ms y vuelve a la línea 1 |
| 2 | opacidad de las líneas | activa: 1; anterior: 0.6; las demás: 0.4 |
| 2 | cronómetro | empieza en 1:24 y suma 1 s cada segundo |
| 3 · Sin conexión | círculo | 200 ms, escala de 0.9 a 1 con fundido |
| 3 | raya del wifi | empieza 150 ms después y se dibuja en 450 ms |
| 3 | tarjeta | 250 ms: sube 12 dp con fundido. El interruptor queda apagado |

- **Reducir movimiento:** las tres vistas muestran su estado final desde el primer cuadro (hay una prueba para eso).
- **Accesibilidad:** las ilustraciones son decorativas (`clearAndSetSemantics`), así que TalkBack no anuncia la letra ni el cronómetro.
- **Pruebas:** 4 JUnit (`OnboardingAnimacionTest`) y 8 de Compose (`OnboardingTest`). Comprueban que la letra avanza, vuelve al inicio y se detiene al salir; que la raya llega al final en menos de 1.2 s; y que con reducir movimiento todo está en su estado final.
- **Capturas:** `ai/handoff/capturas/t15-onboarding-1.png`, `t15-onboarding-2.png` y `t15-onboarding-3.png`, en oscuro y en su estado final.
- **Comparación con Figma** (`design-critique`): la vista 1 es igual. En la 2 y la 3 hay diferencias que ya estaban antes de esta tarea y que no toqué:
  - La línea activa mide 24 sp en la app y 26 en Figma; con 26 se parte en dos renglones.
  - Figma claro 51:1895 no atenúa «una vez más», mientras que el oscuro sí.
  - En claro, el borde del interruptor es distinto.
- **`review-animations`:** no se puede invocar desde la herramienta. Brian decidió revisar las tres vistas al final con `/review-animations` (T009, T016 y T021 quedan sin marcar en `tasks.md`).

## Parte C · Versión 1.0.1
- `versionName` 1.0.1 y `versionCode` 2 (`2ce5967`). Las notas y el README van en `87dcc1f`.
- **APK:** `app/build/outputs/apk/release/Rola-1.0.1.apk`, de 11 374 118 bytes.
- **SHA-256:** `31dd7d3739cac818304ab340611bdbbb4f513e08ab44f57fedc687dc65a9da91`. La compilación del paso final dio un APK idéntico byte por byte.
- **Huella del certificado:** `c90439e5fc8e22039d5e27d39edf5c7f354e13392729fb41e3bf3a8730a305b1`, la misma de la 1.0.0.
- Firma v2, **no depurable**, `targetSdk` 37.
- **Notas:** `docs/release/v1.0.1.md`, solo con lo nuevo. En el README actualicé la sección «Instalar» (versión, suma y enlace a `v1.0.1`) y agregué una línea en «Estado».
- **`ai/handoff/release/`:** sin cambios. Las notas de la 1.0.1 salen de `docs/release/v1.0.1.md`.
- **Pasada en el emulador con la versión firmada**, solo del onboarding, como pidió Brian:
  - Instalación limpia.
  - El abanico abre y el botón de play aparece.
  - La letra avanza (el cronómetro pasó de 1:26 a 1:32).
  - El wifi aparece tachado y el interruptor, apagado.
  - «Empezar» lleva a «Un permiso y listo.».

## Paso final
- `assembleDebug`, `assemblePerfil`, `assembleRelease`, `testDebugUnitTest` y `lintDebug`: pasan.
- `OnboardingTest`: 8 de 8 en el emulador. Las demás pruebas de Compose no se corrieron, por el pedido de Brian.
- `ponytail-review` sobre las vistas: solo hallazgos menores. El diff de la Parte C solo cambia la versión y la documentación.
- `git log` sin líneas de autoría de IA. Push a `origin development`.

## Comandos para Brian (no ejecutados)
**No recompiles `release` antes de publicar:** la suma de arriba es la de este APK.

```bash
git switch main
git merge --ff-only development
git push origin main
git tag -a v1.0.1 -m "Rola 1.0.1"
git push origin v1.0.1
gh release create v1.0.1 app/build/outputs/apk/release/Rola-1.0.1.apk --title "Rola 1.0.1" --notes-file docs/release/v1.0.1.md
```

## Dudas y propuestas
- **REQUIERE REVISIÓN HUMANA:** revisar y publicar con los comandos de arriba. Correr `/review-animations` sobre las tres vistas y sentirlas en el Redmi con `perfil`: el rebote del abanico y del play, el ritmo de la letra y la raya.
- **Propuesta al grafo (DEC-28 `onboarding_animado`):** usar los valores de Figma, que son los implementados: un ángulo de ±10° (en lugar de ±8°) y una opacidad de 0.4 para las líneas lejanas (en lugar de 0.35).
- **Diferencias con Figma** (anteriores a esta tarea): el tamaño de la línea activa (24 sp contra 26), «una vez más» en claro y el borde del interruptor en claro. La sesión de diseño decide si se corrige Figma o la app.
- **README, «Pruebas»:** los conteos (154 unitarias y 150 instrumentadas) no incluyen las pruebas nuevas de esta tarea, y no los cambié porque la tarea no lo pedía.
- **Emulador:**
  - Me quedé sin espacio para instalar. Brian amplió el almacenamiento e hizo Wipe Data.
  - Respaldé las 66 canciones de prueba y las restauré.
  - Al final la app quedó desinstalada, porque las pruebas la quitan.
