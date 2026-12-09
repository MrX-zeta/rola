# Tarea {{NN}} · {{TÍTULO}}

**Estado:** lista para Claude Code
**Escrita:** {{FECHA}} · sesión de diseño
**Rama:** `development`
**Grafo:** {{VERSIÓN}} ({{IDS_NUEVOS}}) · **Spec Kit:** `specs/{{NNN}}-{{nombre}}/` (o «no lleva spec»)
**Ponytail:** off del `/speckit-specify` al `/speckit-analyze`; full el resto.
**Dispositivo:** {{EMULADOR_O_DISPOSITIVO}}
**Skills:** {{SKILLS_Y_CUÁNDO}}

## Respuestas a la tarea {{NN-1}}
- **Aprobada** (o qué falta). Decisiones sobre sus dudas y propuestas, una por línea.

## Paso 0 · Comprobación
- `git log --oneline -3` incluye `docs: sesión de diseño tarea {{NN}}` (o: el encabezado de este archivo dice Tarea {{NN}}). Si no, detente.
- {{CONDICIÓN_EXTRA, p. ej. git tag incluye vX.Y.Z}}

---
## Contexto (ya verificado, no lo redescubras)
- {{LO_QUE_YA_SE_SABE_DEL_CÓDIGO}}
- Sospechosos que debes verificar: {{…}}

## Parte A · {{…}}
Pasos con criterios comprobables.

## Parte B · {{…}} (Spec Kit)
Texto para `/speckit-specify`:
> {{DESCRIPCIÓN_EN_LENGUAJE_DE_USUARIO}}

Propuestas para `/speckit-clarify` (valores, límites, qué no hacer).

## Pruebas
- Unitarias / de interfaz que debe dejar, capturas `ai/handoff/capturas/t{{NN}}-*.png`, suites completas con números.

## Fuera de alcance
- {{…}}

## Commits y reporte
Commits atómicos (`feat(...)`, `fix(...)`, `test(...)`, `docs(spec)`), sin autoría de IA. Reporte en `ai/handoff/reporte.md` con lo que se pide arriba, qué no se pudo probar y los comandos para {{DUEÑO}}.
