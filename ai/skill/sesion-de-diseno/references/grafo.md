# El grafo de conocimiento

Un JSON con `meta`, `nodos` y `aristas`. Claude Code lo busca por id con grep; nunca lo lee entero. Solo lo edita la sesión de diseño.

## meta
- `version` semver: menor por cada revisión con decisiones nuevas, parche para correcciones.
- `actualizado`, `fase` (una línea: qué se hizo y qué sigue).
- `historial`: una entrada por versión `{version, fecha, cambio}`.
- `como_usar_para_agentes`, `tipos_de_nodo`, `estados`, `tipos_de_relacion`.
- `estadisticas`: recuéntalas al añadir nodos o aristas.
- `plan_de_tareas`: `"NN": "título (hecha, revisada AAAA-MM-DD; pendiente del dueño)"`.

## Tipos de nodo e ids
| Tipo | Prefijo | Uso |
|---|---|---|
| proyecto | PRY- | raíz |
| objetivo | OBJ- | qué se busca |
| restriccion | RES- | límites |
| actor | ACT- | quién usa |
| tecnologia | TEC- | librerías |
| decision | DEC- | lo acordado; `detalles` lleva valores e «implementado» |
| invariante | INV- | reglas duras para todo el código |
| pregunta_abierta | PEND- | sin decidir; al resolverse, estado `resuelto` |
| fuera_de_alcance | FDA- | excluido |
| modulo | MOD- | área funcional |
| operacion | OP- | acción del usuario |
| tabla | TBL- | base de datos |
| almacen_clave_valor | KV- | preferencias |
| pantalla | SCR- | vista, con `figma_nodo` (oscuro / claro) |

Estados: `decidido`, `propuesto`, `pendiente`, `descartado`, `fuera_de_alcance`, `obligatorio`, `resuelto`. Lo «propuesto» o «pendiente» no se implementa sin preguntar.

## Editar con seguridad
Edita con un script (cargar JSON → cambiar → `json.dump(..., ensure_ascii=False, indent=2)`) y valida que vuelva a cargar. No reescribas el archivo a mano desde la salida de una herramienta, que puede venir truncada.
