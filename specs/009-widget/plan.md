# Plan de implementación: Widget

**Carpeta**: `specs/009-widget` | **Fecha**: 2026-12-05 | **Spec**: [spec.md](spec.md)

**Entrada**: especificación de `specs/009-widget/spec.md` y restricciones del Paso B3 de la tarea 10.

## Resumen

Un paquete nuevo `feature/widget` con Glance 1.2.0: `RolaWidget` (la tarjeta de SCR-80), `RolaWidgetReceiver` (en el manifiesto con `res/xml/rola_widget_info.xml`) y `WidgetControl`, que manda anterior / reproducir-pausa / siguiente a la sesión de `PlaybackService` con un `MediaController` de una sola vez. El widget no tiene reproductor: lee `AppContainer.nowPlaying` (lo escribe el servicio) o, si no hay, la reproducción guardada (DEC-31). `RolaApp` vuelve a dibujarlo cuando cambian la canción, el estado o el tema. `feature/settings` suma la fila «Agregar widget» en APARIENCIA y la hoja de pasos. La lógica de qué mostrar y qué hace la fila es pura y se prueba con JUnit.

## Contexto técnico

**Lenguaje/versión**: Kotlin 2.4.21 (AGP 9.5.1), Java 11 de destino.

**Dependencias principales**: las instaladas + **`androidx.glance:glance-appwidget:1.2.0`** (pedida por la tarea; TEC-GLANCE; ya en Licencias). Coil para la carátula. Ninguna otra ([research.md](research.md) §1).

**Almacenamiento**: nada nuevo. Lee `PlaybackStore`, `songs` y `theme` ([data-model.md](data-model.md)).

**Pruebas**: JUnit `WidgetStateTest`, `AddWidgetActionTest`. Compose: fila «Agregar widget» (con y sin widget) y hoja de pasos. El widget en sí, a mano ([quickstart.md](quickstart.md)).

**Plataforma**: Android 11 (API 30) a 17. Emulador Pixel; Redmi (HyperOS) conectado.

**Tipo de proyecto**: app móvil de un solo módulo `app`.

**Metas de rendimiento**: respuesta a un botón < 1 s (SC-001); el widget refleja un cambio en < 2 s (SC-002); carátula pedida a 104 dp en píxeles.

**Restricciones**: sin red (INV-01); tokens (INV-04); retroalimentación (INV-05); 48 dp y descripciones (INV-06); la música no depende de la interfaz (INV-11); sin animaciones propias (DEC-28); PEND-08 A (sin color de carátula).

**Escala**: 1 dependencia, 1 paquete con 4 archivos, 1 XML de metadatos, 1 receptor en el manifiesto, cambios en `AppContainer`, `RolaApp`, `PlaybackService`, `SettingsScreen` y `RolaNavHost`, 2 íconos (widgets, palomita ya existe `ic_check`), símbolo de Rola para el widget, textos nuevos.

## Revisión de la constitución

*Puerta: antes de la Fase 0 y otra vez después de la Fase 1.*

| Artículo | Cómo se cumple | Estado |
|---|---|---|
| I. El grafo manda (INV-08, INV-09) | DEC-14 tal cual (Glance, `requestPinAppWidget`, idempotente, instrucciones); dudas respondidas por Brian (aclaraciones 7–10). | ✅ |
| II. Sin conexión (INV-01) | El widget no usa red; Glance no la pide. | ✅ |
| III. Datos y secretos | No se borra ni guarda nada nuevo. | ✅ |
| IV. Tokens (INV-04, DEC-27) | Colores de `RolaDarkColors`/`RolaLightColors`/`RolaColors`; plano, sin relieve. Diferencia anotada: fuente del sistema en lugar de Geist. | ✅ |
| V. Retroalimentación (INV-05) | El botón principal cambia al instante tras la orden; avisos «Confirma en tu inicio» y «Ya está en tu inicio». | ✅ |
| VI. Accesibilidad (INV-06) | 48 dp (Figma dibuja 44: manda INV-06), descripciones, letra en `sp` con una línea. | ✅ |
| VII. La música no se interrumpe (INV-11) | Las órdenes van a la sesión del servicio; abrir o cerrar la app no la toca. | ✅ |
| VIII. Arquitectura (DEC-20) | `feature/widget` (previsto en DEC-20); estado en `AppContainer`. | ✅ |
| IX. Pruebas (DEC-22) | Las de «Pruebas». | ✅ |
| X. Código mínimo | Sin `glance-material3` ni WorkManager; reusa `SessionToken`/`EXTRA_LISTO`, `SongCoverFetcher`, `musicPermission`, `Fila` de Ajustes y el estilo de `ThemeSheet`. | ✅ |
| XI. Español | Textos en `strings.xml`. | ✅ |

**Revisión después del diseño**: sin cambios.

## Estructura del proyecto

### Documentación (esta función)

```text
specs/009-widget/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/interfaces.md
├── checklists/requirements.md
└── tasks.md            # /speckit-tasks
```

### Código fuente (repositorio)

```text
gradle/libs.versions.toml                     # + glance 1.2.0
app/build.gradle.kts                          # + glance-appwidget
app/src/main/AndroidManifest.xml              # + RolaWidgetReceiver
app/src/main/res/xml/rola_widget_info.xml     # NUEVO
app/src/main/res/drawable/ic_widgets.xml      # NUEVO (Figma icon/widgets)
app/src/main/res/drawable/ic_rola_marca.xml   # NUEVO (Figma «Marca» del widget, color del acento)
app/src/main/res/values/strings.xml           # textos del widget, fila y hoja
app/src/main/java/com/luis/rola/
├── AppContainer.kt                 # + nowPlaying
├── RolaApp.kt                      # observa nowPlaying + tema → updateAll
├── core/media/PlaybackService.kt   # publica nowPlaying
├── feature/widget/
│   ├── WidgetState.kt              # NUEVO: NowPlaying, WidgetState, widgetState()
│   ├── RolaWidget.kt               # NUEVO: GlanceAppWidget + receptor + tarjeta
│   └── WidgetControl.kt            # NUEVO: ActionCallback → MediaController
├── feature/settings/
│   ├── AddWidget.kt                # NUEVO: addWidgetAction(), estado del sistema, WidgetStepsSheet
│   └── SettingsScreen.kt           # + fila «Agregar widget»
└── navigation/RolaNavHost.kt       # conecta la fila: pedir, avisos, hoja
app/src/test/.../feature/widget/WidgetStateTest.kt
app/src/test/.../feature/settings/AddWidgetActionTest.kt
app/src/androidTest/.../feature/settings/SettingsScreenTest.kt   # + fila y hoja
```

**Decisión de estructura**: el paquete `feature/widget` ya estaba previsto en DEC-20; la fila y la hoja viven con Ajustes, que es quien las muestra.

## Seguimiento de complejidad

Sin violaciones de la constitución.
