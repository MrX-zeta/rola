# Modelo de datos: Onboarding animado

Sin datos persistentes. Solo estado de interfaz, local a cada ilustración y reiniciado cada vez que la vista vuelve a ser la actual.

| Estado | Tipo | Inicio | Final / reducir movimiento | Cambia |
|---|---|---|---|---|
| Progreso del abanico | 0 → 1 (con rebote) | 0 | 1 | Una vez al activarse |
| Escala del botón reproducir | 0 → 1 (con rebote) | 0 | 1 | A los 250 ms |
| Línea activa | índice 1…N−1 | 1 | 1 | Cada 2.2 s; de N−1 vuelve a 1 con fundido |
| Desplazamiento de la letra | px | arriba la línea 0 | igual | Con resorte tras cada cambio de línea |
| Segundos | entero | 84 (1:24) | 84 | +1 cada 1 s |
| Escala del círculo wifi | 0.9 → 1 | 0.9 | 1 | 200 ms |
| Progreso de la raya | 0 → 1 | 0 | 1 | 450 ms tras 150 ms |
| Progreso de la tarjeta | 0 → 1 | 0 | 1 | 250 ms tras la raya |

**Letra de ejemplo**: 8 líneas, 0–3 del diseño (`ejemplo_letra_1…4`) y 4 inventadas (`ejemplo_letra_5…8`).
