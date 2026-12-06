# Plan de implementación: Borrar historial y tope

**Carpeta**: `specs/010-historial` | **Fecha**: 2026-12-05 | **Spec**: [spec.md](spec.md)

**Entrada**: especificación de `specs/010-historial/spec.md` · Tarea 11 · Parte A · Grafo 1.15.0

## Resumen

Fila «Borrar historial» en Ajustes › BIBLIOTECA (DEC-32, Figma 117:3520 / 117:3532). Al tocarla se borran todas las filas de `play_history` (TBL-HISTORY) en una transacción; el repositorio devuelve una acción «deshacer» que las vuelve a insertar con sus ids y fechas, igual que `LyricsRepository.remove` en «Letras descargadas» (SCR-71). El aviso «Historial borrado» con «Deshacer» sale con el `avisar` existente de `RolaNavHost`. El tope de 5 000 se aplica en la misma transacción que registra una reproducción. Inicio ya reacciona solo porque lee `dao.stats()` como `Flow`.

## Contexto técnico

**Lenguaje/versión**: Kotlin, Jetpack Compose, Material 3
**Dependencias principales**: Room (ya en el proyecto); ninguna nueva
**Almacenamiento**: Room, tabla `play_history` (`id`, `media_id`, `played_at`), base en v3; **sin cambio de esquema**
**Pruebas**: JUnit (lógica pura si la hay), pruebas instrumentadas de Room (`RolaDatabaseTest`) y de Compose (`SettingsScreenTest`)
**Plataforma**: Android, minSdk 30
**Tipo de proyecto**: app móvil, un módulo `:app`
**Metas de rendimiento**: borrar y deshacer con 5 000 filas en < 1 s (SC-001)
**Restricciones**: sin red (INV-01); tokens del tema (INV-04); la música no se toca (INV-11)
**Escala**: hasta 5 000 filas en `play_history`

## Revisión de la constitución

*Puerta: antes de la Fase 0 y otra vez después de la Fase 1.*

| Artículo | Cómo se cumple | Estado |
|---|---|---|
| I. El grafo manda (INV-08, INV-09) | DEC-32 tal cual. Está «propuesto» en el grafo, pero la tarea 11 lo manda construir; se anota en el reporte. Dudas confirmadas por Brian (Aclaraciones). | ✅ |
| II. Sin conexión (INV-01) | Nada de red. | ✅ |
| III. Datos y secretos | Solo se borra el historial de Rola, nunca archivos del usuario (INV-02 no aplica); «Deshacer» lo recupera mientras se ve el aviso. | ✅ |
| IV. Tokens (INV-04, DEC-27) | La fila reutiliza `Fila` de Ajustes con `ic_delete`; sin colores nuevos. | ✅ |
| V. Retroalimentación (INV-05, DEC-09) | Aviso «Historial borrado» con «Deshacer», también con el historial vacío. | ✅ |
| VI. Accesibilidad (INV-06) | `Fila` ya da ≥ 48 dp, contraste del tema y lectura de título y subtítulo. | ✅ |
| VII. La música no se interrumpe (INV-11) | No se toca el reproductor ni la cola. | ✅ |
| VIII. Arquitectura (DEC-20) | `core/database` (DAO), `core/data` (repositorio), `feature/settings` (fila), `navigation` (aviso). | ✅ |
| IX. Pruebas (DEC-22) | Room: tope, borrar y deshacer; Compose: fila y aviso. | ✅ |
| X. Código mínimo | Reusa `Fila`, `avisar`, el patrón «deshacer» de `LyricsRepository.remove`; sin migración. | ✅ |
| XI. Español | Textos nuevos en `strings.xml`. | ✅ |

**Revisión después del diseño**: sin cambios.

## Estructura del proyecto

### Documentación (esta función)

```text
specs/010-historial/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── checklists/requirements.md
└── tasks.md            (lo crea /speckit-tasks)
```

Sin `contracts/`: la función no expone interfaces a otros sistemas.

### Código fuente (repositorio)

```text
app/src/main/java/com/luis/rola/
├── core/database/HistoryDao.kt         # all(), clear(), restore(), add() con tope en transacción
├── core/data/HistoryRepository.kt      # clear(): devuelve la acción «deshacer»
├── feature/settings/SettingsScreen.kt  # fila «Borrar historial» tras «Carpeta de letras»
└── navigation/RolaNavHost.kt           # onClearHistory → aviso con «Deshacer»
app/src/main/res/values/strings.xml     # borrar_historial, borrar_historial_texto, historial_borrado, historial_no_borrado
app/src/androidTest/java/com/luis/rola/
├── core/database/RolaDatabaseTest.kt   # tope 5 001 → 5 000; borrar y restaurar
└── feature/settings/SettingsScreenTest.kt  # la fila existe, se anuncia y llama al callback
```

**Decisión de estructura**: sin archivos nuevos de código; se extienden los existentes.

## Seguimiento de complejidad

Sin violaciones que justificar.
