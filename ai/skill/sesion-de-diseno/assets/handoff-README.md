# Handoff · cómo trabajamos

- **Sesión de diseño:** mantiene el grafo (`ai/context`), diseña en Figma, escribe cada tarea y revisa los reportes.
- **Claude Code:** implementa con pruebas, hace commits y reporta. No decide alcance.
- **{{DUEÑO}}:** aprueba, prueba en su dispositivo y corre los comandos de git.

| Archivo | Quién escribe | Para qué |
|---|---|---|
| `siguiente.md` | Sesión de diseño | La tarea actual, completa |
| `reporte.md` | Claude Code | Qué hizo, comprobaciones reales y preguntas |
| `revisiones-pendientes.md` | Ambos | Lo que necesita decisión o prueba humana |
| `capturas/` | Claude Code | `tNN-descripcion.png` |
| `../context/knowledge-graph.json` | Solo la sesión de diseño | Fuente de verdad |

Estados de `siguiente.md`: `lista` · `en curso` · `esperando revisión` · `esperando <algo>` · `hecha`.

| Tipo de tarea | Spec Kit | Ponytail |
|---|---|---|
| Función nueva | specify → clarify → plan → tasks → analyze → implement | off en la spec, full al implementar |
| Error | spec corta del fallo | full |
| Cierre de tarea | — | `ponytail-review` sobre el diff |
| Cada 4–5 tareas | — | `ponytail-audit` |
