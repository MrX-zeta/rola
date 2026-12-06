# Especificación: Widget

**Carpeta**: `specs/009-widget`

**Creada**: 2026-12-05

**Estado**: Borrador

**Tarea**: `ai/handoff/siguiente.md` · Tarea 10 · Grafo 1.14.0

**Entrada**: «Puedo poner un widget de Rola en mi pantalla de inicio: veo la carátula, el título y el artista de lo que suena (o de lo último que escuché), y con él pauso, reproduzco, paso a la siguiente o regreso a la anterior sin abrir la app. Tocar la carátula o el título abre Rola. En Ajustes, «Agregar widget» me ayuda a ponerlo; si ya lo tengo, me lo dice.»

**Referencias del grafo**: pantallas SCR-80 (Widget, `figma_nodo` 41:1888 / claro 51:5648) y SCR-70 (Ajustes, fila «Agregar widget» en APARIENCIA, 40:1674 / 51:5129); decisiones DEC-14 (widget), DEC-15 (tema y color), DEC-13 (Ajustes), DEC-31 (reproducción guardada), DEC-09 (retroalimentación), DEC-27 (plano y bento), DEC-28 (movimiento); tecnología TEC-GLANCE; módulo MOD-WIDGET; pendiente PEND-08 (resuelto, opción A); invariantes INV-01, INV-04, INV-05, INV-06, INV-11. Ante cualquier duda manda el nodo del grafo y, en lo visual, Figma.

## Aclaraciones

### Sesión 2026-12-05

Respondidas por la tarea 10 (Paso B2), salvo las cuatro últimas, que respondió Brian.

- P: ¿Qué tamaño tiene? → R: 4×2 celdas por defecto, redimensionable a lo ancho, mínimo 3×2; tarjeta horizontal (FR-002). *Reemplazada en la sesión del 2026-12-05 (tarde).*
- P: ¿Qué estados muestra? → R: (1) canción actual sonando o en pausa; (2) sin canción actual pero con reproducción guardada (DEC-31): la última canción, y «Reproducir» la reanuda donde se quedó; (3) sin nada: «Elige una canción» y tocar abre Rola. Sin permiso de música, tocar abre Rola (FR-010 a FR-013).
- P: ¿De qué color es? → R: sigue el tema de Ajustes (sistema/oscuro/claro); tarjeta con el color de superficie del contenedor y botón principal con el acento, como Figma; no toma el color de la carátula (PEND-08 A) (FR-003). *Botón principal reemplazado en la sesión del 2026-12-05 (tarde).*
- P: ¿Cuándo se actualiza? → R: al cambiar la canción, el estado o el tema; no por reloj; sin barra de progreso; carátula al tamaño real con respaldo (FR-030, FR-031, FR-014).
- P: ¿Cómo funciona «Agregar widget»? → R: pide al inicio que lo agregue; si ya hay uno, dice «Ya está en tu inicio» y no pide otro; si el inicio no lo admite o no responde (HyperOS), hoja con los pasos; aviso al pedirlo (FR-041 a FR-043).
- P: ¿Qué pide la accesibilidad? → R: «Anterior», «Reproducir», «Pausar», «Siguiente» como descripciones, objetivos ≥ 48 dp, tarjeta con la descripción de la canción (FR-050, FR-051).
- P: Al tocar la carátula o el título, ¿qué se abre? → R: la app tal como estaba (FR-022).
- P: Con el widget ya puesto, ¿qué hace la fila «Ya está en tu inicio» al tocarla? → R: muestra el aviso «Ya está en tu inicio» sin pedir otro; la flecha cambia por una palomita (FR-042).
- P: Si el inicio acepta la petición pero no muestra nada (HyperOS), ¿cómo se llega a los pasos? → R: el aviso «Confirma en tu inicio» trae la acción «Ver pasos», que abre la hoja; si el sistema rechaza la petición, la hoja sale directo (FR-041, FR-043).
- P: Sin nada reproducido, ¿se ven los botones? → R: no; símbolo de Rola en lugar de la carátula, «Elige una canción» y «Toca para abrir Rola»; toda la tarjeta abre la app (FR-012).

### Sesión 2026-12-05 (tarde) · tras probar en el Redmi (grafo 1.14.1, Figma 112:3470 y 112:3549)

- P: Al achicarlo se corta «Siguiente», ¿qué tamaños hay? → R: solo dos, completo 4×2 y mediano 4×1, siempre con los tres botones. Si baja el ancho, primero se achica la carátula (completo: 122 dp a 360 dp de ancho, 86 dp a 280; mediano: 60 y 52 dp); nunca se ven botones a medias. Contenido centrado en vertical, sin hueco abajo; el mediano no lleva logo (FR-001, FR-002).
- P: ¿De qué color es el botón principal? → R: el de la carátula, como el mini reproductor; sin carátula, el lima de la marca; el ícono con contraste suficiente (PEND-08 ampliado) (FR-003).
- P: ¿Se aceptan 48 dp en anterior/siguiente del mediano aunque Figma dibujaba 40/36? → R: sí; Figma actualizado: el 4×1 mide 73 dp de alto, carátula de 49 dp, anterior y siguiente de 48 dp, reproducir de 44 dp; el título muy cortado a 280 dp se acepta (FR-002).
- P: ¿Hasta dónde se redimensiona? → R: alto de una a dos filas, sin crecer más (límites de redimensionado del widget); ancho el de las 4 columnas de la pantalla (280 a 360 dp), sin encogerse a 3. En 4×2 el contenido va centrado y la carátula escala con el alto (FR-002).
- P: ¿Se reduce una fila más? → R: sí, Brian pide máximo una fila: solo queda el 4×1 (73 dp en el Pixel), sin redimensionar; reemplaza los dos tamaños (FR-002).
- P: ¿Se vuelve a poder ajustar? → R: sí, solo en vertical: de una a dos filas (4×1 y 4×2); el ancho sigue fijo en 4 columnas porque en 3 no caben los tres botones. Reemplaza la respuesta anterior (FR-002).
- P: ¿Con qué tamaño se agrega? → R: 4×1; el 4×2 por defecto se ve muy vacío. Sigue pudiéndose estirar a 4×2 (FR-002).
- P: En el Redmi (HyperOS) el inicio deja estirarlo a ~3 filas y queda vacío, ¿qué se hace? → R: alto mínimo 1 fila (4×1, 73 dp) y máximo 2 (4×2), pedido con `maxResizeHeight` y `resizeMode="horizontal|vertical"`; si el inicio lo ignora y el alto real pasa de 2 filas, la tarjeta se queda con el alto de 2 filas, alineada arriba, y el resto es transparente y no tapa nada. El 4×1 no cambia (FR-002).

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia 1 · Ver y controlar lo que suena desde el inicio (Prioridad: P1)

Con el widget en mi pantalla de inicio quiero ver qué suena y pausar, reanudar o cambiar de canción sin abrir Rola.

**Por qué esta prioridad**: es lo que da valor al widget; sin esto no hay función.

**Prueba independiente**: con el widget ya puesto, reproducir una canción en Rola, salir al inicio y usar anterior, pausar/reproducir y siguiente; la tarjeta cambia con cada acción y la música responde.

**Escenarios de aceptación**:

1. **Dado** que suena una canción, **entonces** el widget muestra su carátula, su título y su artista, y el botón principal dice «Pausar».
2. **Dado** que suena una canción, **cuando** toco «Pausar» en el widget, **entonces** la música se pausa y el botón cambia a «Reproducir».
3. **Dado** que está en pausa, **cuando** toco «Reproducir», **entonces** la música sigue desde donde estaba.
4. **Dado** una cola, **cuando** toco «Siguiente» o «Anterior», **entonces** cambia la canción como lo haría en la app y la tarjeta muestra la nueva.
5. **Dado** que la app está cerrada (quitada de recientes) y la música sigue sonando, **cuando** uso los botones del widget, **entonces** responden igual (INV-11).
6. **Dado** el widget, **cuando** toco la carátula o el título, **entonces** se abre Rola tal como estaba.
7. **Dado** que la canción o el estado cambian desde otra parte (app, notificación, auriculares), **entonces** el widget se actualiza sin que yo haga nada.

---

### Historia 2 · Retomar lo último que escuché (Prioridad: P1)

Si reinicié el teléfono o cerré la app, quiero ver en el widget la última canción y poder reanudarla desde ahí.

**Por qué esta prioridad**: es el caso más común al volver al teléfono; sin esto el widget se queda vacío casi siempre.

**Prueba independiente**: reproducir una canción, pausar a mitad, cerrar Rola (quitarla de recientes), y en el inicio ver la última canción en el widget; tocar «Reproducir» y que suene desde el minuto guardado.

**Escenarios de aceptación**:

1. **Dado** que no suena nada pero hay reproducción guardada (DEC-31), **entonces** el widget muestra la última canción con el botón «Reproducir».
2. **Dado** ese estado, **cuando** toco «Reproducir», **entonces** suena la última canción desde el minuto guardado, con su cola, sin abrir la app.
3. **Dado** ese estado, **cuando** toco «Siguiente» o «Anterior», **entonces** se carga la reproducción guardada y se mueve como en la app, sin abrir la app.

---

### Historia 3 · Widget sin nada que mostrar (Prioridad: P2)

Si nunca reproduje nada, el widget no debe verse roto: me invita a elegir una canción.

**Por qué esta prioridad**: solo pasa al principio, pero un widget vacío o con error da mala impresión.

**Prueba independiente**: con la app recién instalada (o con los datos borrados), poner el widget y ver «Elige una canción»; tocarlo abre Rola.

**Escenarios de aceptación**:

1. **Dado** que no hay canción actual ni reproducción guardada, **entonces** el widget muestra el símbolo de Rola en lugar de la carátula, «Elige una canción» y «Toca para abrir Rola», sin botones.
2. **Dado** ese estado, **cuando** toco cualquier parte del widget, **entonces** se abre Rola.
3. **Dado** que Rola no tiene permiso para leer la música, **cuando** toco el widget, **entonces** se abre Rola (que pide el permiso), y los botones no intentan reproducir.

---

### Historia 4 · Agregar el widget desde Ajustes (Prioridad: P2)

En Ajustes quiero un atajo que ponga el widget en mi inicio o me diga cómo hacerlo, y que me avise si ya lo tengo.

**Por qué esta prioridad**: muchas personas no saben agregar widgets a mano; DEC-13 y DEC-14 lo piden.

**Prueba independiente**: sin widget, tocar «Agregar widget» en Ajustes, aceptar en el diálogo del sistema y ver el widget en el inicio; volver a Ajustes y ver «Ya está en tu inicio».

**Escenarios de aceptación**:

1. **Dado** Ajustes sin widget en el inicio, **entonces** la fila «Agregar widget» dice «Ponlo en tu pantalla de inicio».
2. **Dado** esa fila, **cuando** la toco y el inicio admite agregar widgets desde la app, **entonces** el sistema me pide confirmar y aparece el aviso «Confirma en tu inicio» con «Ver pasos».
3. **Dado** que ya hay un widget de Rola en el inicio, **entonces** la fila dice «Ya está en tu inicio» con una palomita, y tocarla solo muestra ese aviso.
4. **Dado** que el inicio no admite agregar desde la app, **cuando** toco la fila, **entonces** se abre una hoja con los pasos: mantén pulsado el inicio → Widgets → Rola; si lo admite pero no aparece nada, «Ver pasos» del aviso abre la misma hoja.
5. **Dado** que agregué o quité el widget, **cuando** vuelvo a Ajustes, **entonces** la fila refleja el estado actual.

---

### Casos límite

- La canción actual se borra del teléfono: el widget pasa a la siguiente de la cola o, si no queda nada, al estado sin nada.
- La canción no tiene carátula o no se puede leer: el widget muestra el respaldo de carátula de la app, sin error.
- Título o artista muy largos: se cortan con «…» en una línea cada uno; nada se sale de la tarjeta.
- Canción sin artista o con «<unknown>»: se muestra el texto de artista desconocido de la app.
- Varios widgets de Rola a la vez: todos muestran lo mismo y responden igual.
- Se cambia el tema en Ajustes (sistema, oscuro o claro): el widget lo sigue; con «sistema», sigue al modo del teléfono.
- Toques rápidos repetidos en un botón: cada uno es una orden normal, sin cerrar la app ni dejar el widget en un estado falso.
- Se cambia el tamaño del widget: a lo ancho se reparte el espacio sin deformar la carátula; por debajo del mínimo no se deja.
- Letra del sistema grande: título y artista siguen en una línea con «…»; los botones conservan su tamaño.
- El teléfono se reinicia: el widget muestra la reproducción guardada (Historia 2) sin abrir la app.
- El temporizador de apagado pausa la música: el widget pasa a «Reproducir».
- «Reducir movimiento»: el widget no anima nada en ningún caso.

## Requisitos *(obligatorio)*

### Requisitos funcionales

**Tarjeta (SCR-80, DEC-14)**

- **FR-001**: El widget DEBE mostrar una tarjeta horizontal con, de izquierda a derecha: carátula cuadrada de esquinas redondeadas; título y artista; y los botones «Anterior», «Reproducir/Pausar» (principal, más grande) y «Siguiente». En completo (4×2) los botones van debajo del título y el símbolo pequeño de Rola arriba a la derecha; en mediano (4×1) los botones van a la derecha del título y no hay símbolo. El contenido va centrado en vertical (Figma 112:3470 / 112:3549).
- **FR-002**: El widget DEBE tener dos tamaños, mediano 4×1 (por defecto) y completo 4×2, y redimensionarse solo en vertical, de una a dos filas, sin crecer más; ancho fijo de 4 columnas (280 a 360 dp), sin encogerse a 3. Si el ancho baja, se achica la carátula (completo 122 → 86 dp, y escala con el alto; mediano: 49 dp en una fila de 73 dp); los tres botones se ven siempre enteros (anterior y siguiente de 48 dp, reproducir de 44 dp en mediano). Si el inicio deja estirarlo más de 2 filas, la tarjeta DEBE quedarse con el alto de 2 filas, alineada arriba, y el resto transparente sin tapar nada.
- **FR-003**: La tarjeta DEBE usar los colores del tema elegido en Ajustes (sistema/oscuro/claro). Solo el botón reproducir/pausa toma el color de la carátula, como el mini reproductor; sin carátula, el lima de la marca; su ícono con contraste suficiente (PEND-08 ampliado).
- **FR-004**: Título y artista DEBEN mostrarse en una línea cada uno, cortados con «…» si no caben.

**Estados**

- **FR-010**: Con canción actual (sonando o en pausa), el widget DEBE mostrar su carátula, título, artista y el botón principal según el estado («Pausar» si suena, «Reproducir» si no).
- **FR-011**: Sin canción actual pero con reproducción guardada (DEC-31), el widget DEBE mostrar la última canción en pausa; «Reproducir» la reanuda desde el minuto guardado con su cola.
- **FR-012**: Sin canción actual ni reproducción guardada, el widget DEBE mostrar el símbolo de Rola en lugar de la carátula, «Elige una canción» y «Toca para abrir Rola», sin botones; tocar cualquier parte abre Rola.
- **FR-013**: Sin permiso para leer la música, tocar el widget DEBE abrir Rola; los botones no intentan reproducir.
- **FR-014**: Si la canción no tiene carátula, DEBE mostrarse el respaldo de carátula de la app.

**Controles**

- **FR-020**: «Anterior», «Reproducir/Pausar» y «Siguiente» DEBEN mandar la orden a la reproducción de Rola sin abrir la app, también con la app cerrada (INV-11).
- **FR-021**: Las órdenes DEBEN comportarse igual que los mismos botones dentro de la app (cola, aleatorio, repetir).
- **FR-022**: Tocar la carátula o el título DEBE abrir Rola tal como estaba (sin forzar una pantalla).

**Actualización**

- **FR-030**: El widget DEBE actualizarse cuando cambian la canción, el estado de reproducción o el tema, y NO por reloj; no muestra barra de progreso ni tiempo.
- **FR-031**: La carátula DEBE pedirse al tamaño con que se muestra.

**Agregar widget (SCR-70, DEC-13, DEC-14)**

- **FR-040**: Ajustes DEBE tener la fila «Agregar widget» en APARIENCIA, debajo de «Tema», con ícono de widgets, como Figma.
- **FR-041**: Sin widget en el inicio, la fila DEBE decir «Ponlo en tu pantalla de inicio»; tocarla pide al inicio agregarlo y muestra el aviso «Confirma en tu inicio» con la acción «Ver pasos» (DEC-09).
- **FR-042**: Con al menos un widget en el inicio, la fila DEBE decir «Ya está en tu inicio», mostrar una palomita en lugar de la flecha y NO pedir otro; tocarla muestra el aviso «Ya está en tu inicio».
- **FR-043**: Si el inicio no admite agregar desde la app, tocar la fila DEBE abrir directo una hoja con los pasos: mantén pulsado el inicio → Widgets → Rola. Si lo admite pero no responde, la misma hoja se abre con «Ver pasos» del aviso.
- **FR-044**: La fila DEBE reflejar el estado actual cada vez que se vuelve a Ajustes.

**Accesibilidad (INV-06)**

- **FR-050**: Cada botón DEBE tener descripción («Anterior», «Reproducir», «Pausar», «Siguiente») y un objetivo táctil ≥ 48 dp.
- **FR-051**: La tarjeta DEBE describir la canción (título y artista) a los lectores de pantalla.
- **FR-052**: Los textos DEBEN tener contraste ≥ 4.5:1 en oscuro y en claro.

**Movimiento (DEC-28)**

- **FR-060**: El widget no tiene animaciones propias; la hoja de pasos usa la animación de hojas de siempre.

### Entidades clave

- **Estado del widget**: lo que muestra la tarjeta. Canción (título, artista, carátula) o ninguna; si suena; y si tocar abre la app en lugar de mandar órdenes. Se deriva de la reproducción actual, de la reproducción guardada (DEC-31) y del permiso de música; no se guarda aparte.
- **Presencia del widget**: si hay al menos un widget de Rola en el inicio. La da el sistema; no se guarda.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: Pausar, reanudar o cambiar de canción desde el widget toma 1 toque y la música responde en menos de 1 s, con la app abierta o cerrada.
- **SC-002**: Tras cualquier cambio de canción o de estado, el widget lo refleja en menos de 2 s.
- **SC-003**: Tras reiniciar el teléfono, el widget muestra la última canción y la reanuda desde el minuto guardado con 1 toque.
- **SC-004**: Desde Ajustes, agregar el widget toma como máximo 2 toques (la fila y la confirmación del sistema) en inicios que lo admiten.
- **SC-005**: El widget no hace ninguna conexión de red.
- **SC-006**: La tarjeta y la fila de Ajustes coinciden con Figma en contenido y tokens, en oscuro y en claro.

## Supuestos

- El widget no tiene reproductor propio: manda las órdenes a la misma reproducción de la app.
- Figma muestra el widget sobre la pantalla de inicio solo como contexto; se construye la tarjeta.
- Los botones anterior y siguiente miden 44 dp en Figma; por INV-06 se hacen de 48 dp.
- La hoja de pasos reutiliza el estilo de las hojas existentes; sus textos no están en Figma y se proponen en el plan.
