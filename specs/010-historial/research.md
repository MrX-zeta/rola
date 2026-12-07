# Investigación: Borrar historial y tope

## 1. Dónde se aplica el tope

- **Decisión**: en `HistoryDao`, un método `@Transaction` que inserta la reproducción y después borra lo que pase de 5 000: `DELETE FROM play_history WHERE id NOT IN (SELECT id FROM play_history ORDER BY played_at DESC, id DESC LIMIT 5000)`.
- **Por qué**: la spec lo pide al registrar, no en un trabajo aparte (FR-009). En una transacción no queda nunca un estado con más de 5 000. `id DESC` desempata dos reproducciones con la misma hora.
- **Alternativas**: un `TRIGGER` de SQLite (necesita migración; descartado); WorkManager periódico (la spec lo descarta).

## 2. Cómo funciona «Deshacer»

- **Decisión**: `HistoryRepository.clear()` lee todas las filas, las borra en una transacción y devuelve `suspend () -> Unit` que las vuelve a insertar con sus `id` y `played_at` originales (`@Insert(onConflict = IGNORE)`), y aplica el tope. Es el mismo patrón que `LyricsRepository.remove` en «Letras descargadas».
- **Por qué**: «Deshacer» solo vive mientras el aviso está visible (aclaración); la lista en memoria se va con el aviso. Con 5 000 filas de 3 números la lista ocupa unos 120 KB.
- **Casos**: si mientras tanto se registró una reproducción nueva, tiene un `id` mayor y no choca; tras restaurar se aplica el tope, así que se quedan las 5 000 más recientes. Dos borrados seguidos: el segundo aviso reemplaza al primero (`avisar` ya descarta el anterior) y su «Deshacer» restaura lo que había antes del segundo borrado.
- **Alternativas**: columna «borrado» con borrado diferido (necesita migración y limpieza; descartado).

## 3. Inicio tras borrar

- **Decisión**: sin cambios. `HomeViewModel` lee `HistoryRepository.listened`, que sale de `dao.stats()` como `Flow`; con la tabla vacía `recent` queda vacío y se muestra SCR-11, como confirmó Brian.

## 4. Errores de disco

- **Decisión**: `clear()` devuelve `null` si SQLite falla (disco lleno, base bloqueada); entonces sale el aviso «No se pudo borrar el historial» sin «Deshacer», y la tabla queda como estaba (la transacción se revierte). Así siempre hay respuesta visible (INV-05) y nunca se dice «borrado» cuando no lo está.
- **Alternativas**: callar el error (deja al usuario sin saber); dejar que la app se cierre (peor).

## 5. Ícono y textos

- **Decisión**: `ic_delete` (ya existe). Textos: «Borrar historial», «Quita «Escuchado hace poco» y los conteos», «Historial borrado», «No se pudo borrar el historial» y el `deshacer` existente.
