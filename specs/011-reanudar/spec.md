# Especificación: Reanudar con la app cerrada

**Carpeta**: `specs/011-reanudar`

**Creada**: 2026-12-05

**Estado**: Borrador

**Tarea**: `ai/handoff/siguiente.md` · Tarea 11 · Parte B · Grafo 1.15.0

**Entrada**: «Con Rola cerrada (deslizada de recientes), al pulsar play en los audífonos, en la notificación de medios o en el widget, la música vuelve a sonar donde me quedé: misma cola, misma canción y minuto exacto, aleatorio, repetir y origen. Las canciones que ya no están en el teléfono se omiten. Si no hay nada guardado, no pasa nada. Abrir la app nunca hace que suene sola; solo suena cuando alguien pulsa play.»

**Referencias del grafo**: PEND-11 (reanudar desde audífonos con la app cerrada; pregunta abierta, la tarea 11 la manda resolver); DEC-31 (persistencia de la reproducción: qué se guarda y que al abrir se restaura en pausa); TBL-QUEUE (cola guardada); SCR-80 (widget); INV-11 (la música solo se detiene o empieza por acción del usuario). Ante cualquier duda manda el nodo del grafo.

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia 1 · Seguir escuchando sin abrir la app (Prioridad: P1)

Escuché música, cerré Rola deslizándola de recientes. Más tarde pulso play en mis audífonos (o en la notificación de medios, o en el widget) y la música sigue donde se quedó.

**Por qué esta prioridad**: es todo el valor de la función; hoy hay que abrir la app para recuperar la cola.

**Prueba independiente**: escuchar una canción hasta un minuto conocido, cerrar la app, mandar «reproducir» desde fuera y comprobar que suena esa canción desde ese minuto.

**Escenarios de aceptación**:

1. **Dado** que dejé la cola en la canción 3 en el minuto 1:20 con aleatorio y repetir activos, **cuando** cierro la app y pulso play en los audífonos, **entonces** suena la canción 3 desde 1:20, con la misma cola, aleatorio y repetir.
2. **Dado** lo mismo, **cuando** pulso play en el widget o en la notificación, **entonces** pasa lo mismo.
3. **Dado** que una canción de la cola ya no está en el teléfono, **cuando** reanudo, **entonces** se omite y el resto suena en su orden; si era la canción actual, suena la siguiente disponible desde el principio.
4. **Dado** que reanudé desde fuera, **cuando** abro la app, **entonces** veo lo que está sonando (origen incluido) sin cortes.

---

### Historia 2 · Nada que reanudar (Prioridad: P2)

**Prueba independiente**: con la app recién instalada (sin cola guardada), mandar «reproducir» desde fuera.

**Escenarios de aceptación**:

1. **Dado** que no hay nada guardado, **cuando** pulso play en los audífonos con la app cerrada, **entonces** no suena nada y no aparece ningún error.
2. **Dado** que todas las canciones guardadas ya no existen, **cuando** pulso play, **entonces** no suena nada.

### Casos límite

- Abrir la app con algo guardado sigue restaurando en pausa: nunca suena sola (DEC-31 sin cambios).
- Pulsar play dos veces seguidas no duplica la cola ni reinicia la canción.
- Si la reanudación tarda o falla al leer lo guardado, la app no se cierra; simplemente no suena.
- El temporizador de sueño no se reanuda (DEC-31 no lo guarda).

## Requisitos *(obligatorio)*

### Requisitos funcionales

- **FR-001**: Con la app cerrada, una orden de reproducir desde audífonos, notificación de medios o widget DEBE reanudar lo guardado por DEC-31: cola en su orden, canción actual, minuto exacto, aleatorio, repetir y origen.
- **FR-002**: Las canciones guardadas que ya no existen en el teléfono DEBEN omitirse; si era la actual, se pasa a la siguiente disponible desde el inicio.
- **FR-003**: Sin nada guardado (o sin ninguna canción existente), la orden NO DEBE reproducir nada ni mostrar error.
- **FR-004**: Abrir la app NO DEBE empezar la reproducción; solo una orden explícita de reproducir lo hace (DEC-31, INV-11).
- **FR-005**: La reanudación y la restauración al abrir la app DEBEN usar la misma lectura de lo guardado, para que den el mismo resultado.
- **FR-006**: El widget DEBE seguir funcionando con la app cerrada, por la misma ruta que los audífonos.
- **FR-007**: Un fallo al leer lo guardado NO DEBE cerrar la app.

### Entidades clave

- **Cola guardada** (TBL-QUEUE y preferencias de DEC-31): canciones en orden, orden de reproducción, canción actual, minuto, aleatorio, repetir y origen. Solo se lee; no cambia su forma.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: Con la app cerrada, pulsar play hace sonar la canción guardada en menos de 2 s, a no más de 1 s del minuto donde quedó.
- **SC-002**: En 10 de 10 aperturas de la app con cola guardada, la música no empieza sola.
- **SC-003**: Con una canción borrada en la cola, la reanudación suena sin error y la omite.
- **SC-004**: Sin nada guardado, pulsar play no produce sonido ni cierre de la app.

## Supuestos

- Lo que se guarda y cada cuánto ya lo resuelve DEC-31 (tarea 07); esta función solo lo usa.
- «Cerrada» incluye deslizarla de recientes y que el sistema la haya cerrado; no incluye «Forzar detención» desde Ajustes del sistema, que Android bloquea para todas las apps.
- La prueba con audífonos reales la hace Brian en el Redmi; en el emulador se simula con la tecla de reproducir.
