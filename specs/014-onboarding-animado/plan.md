# Plan de implementación: Onboarding animado

**Carpeta**: `specs/014-onboarding-animado` | **Fecha**: 2026-12-06 | **Spec**: [spec.md](spec.md)

## Resumen
Tres vistas, un commit cada una, en el orden de la tarea (ver [research.md](research.md)):
1. **Bienvenida**: el abanico con un progreso de 0 a 1 (resorte con rebote leve) que lleva las laterales de apiladas a su lugar de Figma (±10°) y escala la del frente de 0.94 a 1; el botón de reproducir entra con su propio resorte con rebote al final. El paralaje mueve cada carátula con un factor distinto según el desplazamiento del pager, leído al dibujar.
2. **Letras**: un índice de línea que avanza cada 2.2 s mientras la vista es la actual; la lista se desplaza con resorte dentro de una ventana recortada del alto del diseño; al llegar a la última se funde y vuelve. El cronómetro es un contador de segundos desde 84 (1:24).
3. **Sin conexión**: tres pasos en secuencia (círculo, raya, tarjeta), cada uno con su progreso; la raya se dibuja desde su punto de arriba hasta el de abajo con ese progreso.

Las tres comparten una sola idea: «activa» = la página donde el pager se asentó (`settledPage`) y con la app a la vista (ciclo de vida `STARTED`). Cada vista lanza su efecto con esa clave: se reinicia al volver y se cancela al salir. Con reducir movimiento, cada progreso nace en 1 (o en su valor del diseño) y no se lanza ningún efecto.

## Contexto técnico
- **Lenguaje**: Kotlin, Compose (BOM 2026.09.00), Material 3.
- **Dependencias nuevas**: ninguna. Solo `Animatable`, `spring`, `tween`, `LaunchedEffect`, `graphicsLayer` y `Canvas`.
- **Recursos nuevos**: ninguno. `ic_wifi` ya son solo los arcos y la raya ya se dibuja aparte (aclaración de la spec). Tres a cuatro textos nuevos en `strings.xml` (líneas inventadas).
- **Almacenamiento**: sin cambios.
- **Pruebas**:
  - JUnit (`app/src/test/.../feature/onboarding/OnboardingAnimacionTest.kt`): siguiente línea y vuelta, texto del cronómetro, opacidad por distancia con signo, pose del abanico por progreso.
  - Compose (`OnboardingTest`): la vista 2 cambia de línea con el reloj de pruebas y se detiene al dejar de ser la actual; la raya llega a su estado final; con reducir movimiento las tres están en su estado final desde el primer cuadro. Para observarlo sin anunciar nada a TalkBack, cada ilustración expone una propiedad de semántica propia (no la leen los servicios de accesibilidad) con su estado.
- **Plataforma**: minSdk 30. Medición en la compilación `perfil`.

## Revisión de la constitución
| Artículo | Cómo se cumple | Estado |
|---|---|---|
| I. El grafo manda | Valores de DEC-28 `onboarding_animado`; dos choques con Figma (ángulo y opacidades) resueltos por INV-08 a favor del diseño y anotados para el reporte. | ✅ |
| II. Sin conexión | Sin red. | ✅ |
| III. Datos del usuario | No toca archivos ni preferencias (solo `onboarding_completed`, igual que hoy). | ✅ |
| IV. Tokens | Tiempos, factores y opacidades con nombre en `RolaMotion`; colores del tema e `RolaIlustracion`. | ✅ |
| V. Retroalimentación | Sin operaciones nuevas del usuario. | ✅ |
| VI. Accesibilidad | Reducir movimiento: estado final desde el primer cuadro. Letra y cronómetro siguen bajo `clearAndSetSemantics {}`: nada se anuncia. Tamaño de letra: la ventana de la letra recorta y `AjustarAlto` sigue encogiendo. | ✅ |
| VII. Reproducción | Ningún cambio toca el reproductor. | ✅ |
| VIII. Arquitectura | Solo `feature/onboarding` y `core/designsystem/Motion.kt`. | ✅ |
| IX. Pruebas | JUnit y Compose de la tarea. | ✅ |
| X. Código mínimo | Un efecto por vista con clave «activa»; funciones puras pequeñas; sin estado nuevo fuera de las ilustraciones. | ✅ |

**Excepción justificada**: el abanico (≈ 500 ms) y la raya (≈ 450 ms) superan el tope de 300 ms de DEC-28; `onboarding_animado` los fija expresamente.

## Estructura
```text
app/src/main/java/com/luis/rola/
  core/designsystem/Motion.kt                    # constantes ONB_* con nombre (1, 2, 3)
  feature/onboarding/OnboardingAnimacion.kt      # nuevo: funciones puras y llaves de semántica de prueba
  feature/onboarding/OnboardingScreen.kt         # «activa» por página; paralaje y quita la entrada vieja de la vista 1
  feature/onboarding/OnboardingIllustrations.kt  # abanico (1), letra y cronómetro (2), wifi y tarjeta (3)
app/src/main/res/values/strings.xml              # líneas inventadas (2)
app/src/test/java/com/luis/rola/feature/onboarding/OnboardingAnimacionTest.kt   # nuevo
app/src/androidTest/java/com/luis/rola/feature/onboarding/OnboardingTest.kt     # pruebas nuevas
```

## Riesgos
- **Alto de la letra**: la activa usa un estilo mayor y puede ocupar dos renglones; la ventana tiene alto fijo calculado con el estilo (tres líneas normales y una activa de dos renglones, como el diseño), así la tarjeta no salta.
- **Pruebas con reloj**: la vista 2 tiene un bucle infinito; las pruebas usan `autoAdvance = false` para que `waitForIdle` no espere para siempre.
- **Pruebas existentes**: `OnboardingTest` navega con «Siguiente»; los bucles no deben bloquear `waitForIdle` en las pruebas que no apagan el reloj automático. Se verifica corriéndolas todas.
