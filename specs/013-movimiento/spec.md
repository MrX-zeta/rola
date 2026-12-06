# Especificación: Movimiento

**Carpeta**: `specs/013-movimiento`

**Creada**: 2026-12-06

**Estado**: Borrador

**Tarea**: `ai/handoff/siguiente.md` · Tarea 13 · Grafo 1.18.0

**Entrada**: «Quiero que los movimientos de Rola se sientan suaves y claros, sin ser lentos: 1) la cascada de canciones al entrar a Biblioteca es más pausada; 2) en Reproduciendo, al cambiar de canción la carátula, el título, el artista y los colores se funden, y la pantalla sube y baja con suavidad desde la mini tarjeta; 3) el ícono de reproducir/pausa se transforma y el botón responde al toque; 4) el corazón de favoritos dura lo suficiente para apreciarse; 5) al borrar una fila (cola, lista, letras descargadas, canción) sale con animación y las demás suben, y «Deshacer» la devuelve con animación; 6) al entrar a una lista, álbum o artista la pantalla entra deslizando; 7) los botones repetir y aleatorio responden al toque y cambian de estado con animación; 8) al cambiar entre Listas, Álbumes, Artistas y Canciones el contenido se funde con un pequeño desplazamiento; 9) la canción que suena lleva tres barras que se mueven, en la cola y en Biblioteca, listas, álbum, artista, Favoritas y Buscar. Con «reducir movimiento» todo es instantáneo o un fundido muy corto.»

**Referencias del grafo**: DEC-28 (en especial `detalles.pulido_2026_12`, que trae cada valor), DEC-36 (barras «sonando»), DEC-29 (corazón), DEC-04 (gestos de la tarjeta y Reproduciendo), DEC-24 (cola), DEC-35 (cierre deslizando), DEC-09 (retroalimentación), INV-06 (reducir movimiento), INV-11 (la música no se detiene). Pantallas: SCR-20 a SCR-25 (Biblioteca, álbum, artista), SCR-32 (lista y Favoritas), SCR-40 (Buscar), SCR-50 (mini tarjeta), SCR-51 (Reproduciendo), SCR-52 (cola), SCR-71 (letras descargadas). Figma de las barras: 32:691 / 51:2428 (Biblioteca), 34:1401 / 51:3969 (lista), 36:1590 (cola). Ante cualquier duda manda el nodo del grafo.

## Aclaraciones

### Sesión 2026-12-06

Valores de DEC-28 `pulido_2026_12` y propuestas de la tarea 13, aceptados tal cual; dos dudas confirmadas con Brian.

- P: ¿Dónde viven los valores? → R: en el objeto de movimiento del sistema de diseño, constantes con nombre y un comentario con el pedido de Brian; sin números de movimiento en las pantallas.
- P: ¿Qué significa el tope de 300 ms de la cascada? → R: por fila. Escalón 40 ms, 300 ms por fila, subida 12 dp, máximo 8 filas (conjunto ≈ 580 ms).
- P: ¿La cascada nueva se aplica también a Inicio y a Buscar, que comparten el mismo reloj? → R (Brian): sí, un solo juego de valores en las tres.
- P: ¿Se rehace la apertura de Reproduciendo con un elemento compartido? → R: no si ya crece desde la tarjeta; se ajustan tiempos (300 ms entrada / 200 ms salida) y se decide midiendo.
- P: ¿Cómo se marca la fila actual en Buscar? → R (Brian): barras en el color primario de las demás listas; el título conserva el resaltado de la coincidencia.
- P: ¿Qué filas llevan barras? → R: solo la actual; las de la cola y las listas de DEC-36; reemplazan el ecualizador fijo de la cola.
- P: ¿Qué pasa con la raíz de Biblioteca al entrar a una hija? → R: no se anima ni sale de la composición (DEC-28 `biblioteca_fuera_del_navhost`); el fundido entre pestañas de la barra no cambia.

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia 1 · Saber qué suena de un vistazo (Prioridad: P1)

Abro Biblioteca, una lista, un álbum, un artista, Favoritas, Buscar o la cola, y la canción que suena lleva tres barras que suben y bajan junto al ⋮. Si pongo pausa, las barras se quedan quietas.

**Por qué esta prioridad**: hoy las barras de la cola no se mueven y en las listas no hay ninguna; es lo que más se ve.

**Prueba independiente**: reproducir una canción y recorrer cada pantalla con la música sonando y en pausa.

**Escenarios de aceptación**:

1. **Dado** que suena una canción, **cuando** la veo en cualquiera de esas listas, **entonces** solo su fila lleva las tres barras, a la izquierda del ⋮, con el color de su título, y se mueven.
2. **Dado** la misma canción en pausa, **entonces** las barras quedan quietas a media altura.
3. **Dado** que cambia la canción, **entonces** las barras pasan a la fila nueva y la anterior ya no las lleva.
4. **Dado** un título largo, **entonces** el título se acorta antes de las barras; nada se encima.
5. **Dado** «reducir movimiento», **entonces** las barras se ven quietas.

---

### Historia 2 · Reproduciendo cambia de canción con suavidad (Prioridad: P1)

Con Reproduciendo abierta, paso a la siguiente canción y la carátula, el título, el artista y los colores se funden en los nuevos en lugar de saltar.

**Por qué esta prioridad**: Brian lo vio brusco y sin animación.

**Prueba independiente**: tocar «siguiente» varias veces con Reproduciendo abierta.

**Escenarios de aceptación**:

1. **Dado** Reproduciendo abierta, **cuando** cambia la canción (botón, gesto o fin de la canción), **entonces** la carátula nueva aparece con un fundido cruzado, el título y el artista se funden y los colores de fondo y botones pasan a los nuevos sin saltar.
2. **Dado** que toco «siguiente» varias veces seguidas, **entonces** cada cambio sigue desde donde va, sin parpadeos ni saltos a un color neutro.
3. **Dado** la mini tarjeta, **cuando** toco o deslizo hacia arriba, **entonces** Reproduciendo crece desde la tarjeta y, al cerrar, vuelve a ella; sigue al dedo y se puede interrumpir (DEC-04).

---

### Historia 3 · Botones que responden (Prioridad: P1)

Toco reproducir/pausa, repetir o aleatorio y el botón se hunde un poco y el ícono cambia con una transición, no de golpe.

**Por qué esta prioridad**: son los botones que más se tocan.

**Prueba independiente**: tocar cada botón en la mini tarjeta y en Reproduciendo.

**Escenarios de aceptación**:

1. **Dado** reproducir/pausa (mini tarjeta y Reproduciendo), **cuando** lo pulso, **entonces** el botón baja un poco mientras lo mantengo y vuelve al soltar; el ícono cambia con fundido y un pequeño crecimiento.
2. **Dado** repetir o aleatorio, **cuando** lo toco, **entonces** el ícono hace un pulso, su color cambia con transición y siento una vibración ligera.
3. **Dado** repetir, **cuando** paso a «repetir una», **entonces** el «1» aparece creciendo con un fundido.
4. **Dado** que toco varias veces rápido, **entonces** cada animación sigue desde donde va, sin saltos.

---

### Historia 4 · Borrar y deshacer se ve (Prioridad: P2)

Quito una canción de la cola o de una lista, o una letra descargada, y la fila se desvanece y se cierra mientras las demás suben. Si toco «Deshacer», vuelve a su lugar con animación.

**Por qué esta prioridad**: hoy la fila desaparece de golpe en las listas y en las letras.

**Prueba independiente**: quitar una canción de la cola y deshacer; lo mismo en una lista y en letras descargadas.

**Escenarios de aceptación**:

1. **Dado** la cola, una lista, Favoritas o letras descargadas, **cuando** quito una fila, **entonces** sale con fundido y se cierra, y las demás suben.
2. **Dado** el aviso, **cuando** toco «Deshacer», **entonces** la fila vuelve a su lugar con animación.
3. **Dado** que borro una canción del teléfono, **entonces** su fila sale con la misma animación de donde estaba.
4. **Dado** la cola, **cuando** arrastro una fila por el asa, **entonces** se reordena como hoy (DEC-24) y la hoja no se cierra (DEC-35).

---

### Historia 5 · Navegar dentro de Biblioteca se entiende (Prioridad: P2)

Al entrar a una lista, álbum o artista, la pantalla entra deslizando un poco desde la derecha; al volver, sale hacia ese lado. Al cambiar de chip, el contenido se funde con un pequeño desplazamiento hacia el lado del chip nuevo.

**Por qué esta prioridad**: hoy todo cambia con el mismo fundido y no se distingue «entrar» de «cambiar de pestaña».

**Prueba independiente**: entrar y volver de una lista, un álbum y un artista; pasar por los cuatro chips en ambos sentidos.

**Escenarios de aceptación**:

1. **Dado** Biblioteca, **cuando** abro una lista, álbum o artista, **entonces** entra deslizando desde la derecha con fundido; al volver, sale por la derecha y Biblioteca no se mueve.
2. **Dado** los chips, **cuando** paso de Listas a Canciones, **entonces** el contenido se funde desplazándose hacia la izquierda (llega desde la derecha); al revés, al contrario. El chip activo cambia de fondo con transición.
3. **Dado** que cambio de chip y vuelvo, **entonces** cada pestaña conserva su posición de desplazamiento y su abecedario.
4. **Dado** que cambio de chip, **entonces** no hay cascada.

---

### Historia 6 · Cascada y corazón con el tiempo justo (Prioridad: P2)

Al entrar a Biblioteca las filas aparecen una tras otra, más pausado que hoy. Al marcar una favorita el corazón rebota y lanza su ráfaga con el tiempo suficiente para verla.

**Por qué esta prioridad**: Brian vio la cascada «muy rápida y brusca» y el corazón «dura muy poco».

**Prueba independiente**: cambiar a Biblioteca desde otra pestaña; marcar y desmarcar una favorita.

**Escenarios de aceptación**:

1. **Dado** otra pestaña, **cuando** entro a Biblioteca, **entonces** hasta 8 filas aparecen en cascada, subiendo un poco con fundido; las demás ya están.
2. **Dado** Reproduciendo, **cuando** marco favorita, **entonces** el corazón crece, rebota y se asienta, con su ráfaga y vibración; **cuando** desmarco, vuelve al contorno sin ráfaga, más rápido.

### Casos límite

- «Reducir movimiento» (o «Quitar animaciones» de Android): ninguna de estas animaciones desplaza ni escala; todo es instantáneo o un fundido de ≤ 100 ms. Las barras quedan quietas, sin cascada, sin rebote del corazón (solo cambia el relleno, con vibración).
- Cambio de canción mientras se arrastra la portada de Reproduciendo: el gesto termina como hoy y la carátula nueva entra con su fundido.
- Cambio de canción con Reproduciendo cerrada: la mini tarjeta no anima el cambio (como hoy).
- Quitar varias filas rápido o deshacer a media salida: cada fila sigue desde donde va; ninguna queda a medias ni duplicada.
- Volver de una lista con Atrás del sistema a media entrada: la salida sigue desde donde iba.
- Cambiar de chip varias veces rápido: el contenido termina en el último chip sin mezclar pestañas.
- Canción actual que no está en la lista abierta (otra lista, otro álbum): ninguna fila lleva barras.
- Muchas filas visibles: las barras no hacen que la lista vaya a saltos (solo la fila actual se mueve).
- La música nunca se detiene por abrir, cerrar o cambiar de pantalla (INV-11).

## Requisitos *(obligatorio)*

### Requisitos funcionales

- **FR-001**: Todos los valores de movimiento (duraciones, curvas, distancias, escalas, resortes) DEBEN vivir en un solo lugar del sistema de diseño, con nombre, para poder ajustarlos en una línea; las pantallas NO DEBEN llevar números de movimiento sueltos.
- **FR-002**: La cascada DEBE seguir DEC-28 `pulido_2026_12.cascada` (por fila, fundido y subida, hasta 8 filas escalonadas) en Biblioteca, Inicio y Buscar, con los mismos valores; en Biblioteca solo al entrar, nunca al cambiar de chip; sin cascada con reducir movimiento.
- **FR-003**: Al cambiar de canción con Reproduciendo abierta, carátula, título y artista DEBEN cambiar con fundido cruzado y los colores de la portada con transición, con los tiempos de DEC-28 `pulido_2026_12.reproduciendo`.
- **FR-004**: Abrir y cerrar Reproduciendo DEBE crecer desde la mini tarjeta y volver a ella, seguir al dedo e interrumpirse (DEC-04), con los tiempos de DEC-28.
- **FR-005**: Reproducir/pausa (mini tarjeta y Reproduciendo) DEBE cambiar de ícono con fundido y escala y hundirse al pulsar, según DEC-28 `pulido_2026_12.reproducir_pausa`.
- **FR-006**: El corazón DEBE seguir DEC-28 `pulido_2026_12.corazon` y DEC-29 (rebote, ráfaga, vibración al marcar; salida corta sin ráfaga al desmarcar).
- **FR-007**: Quitar una fila de la cola, de una lista o Favoritas, de letras descargadas, o borrar una canción del teléfono DEBE animar su salida y la subida de las demás; «Deshacer» DEBE animar su vuelta (DEC-28 `pulido_2026_12.borrado`).
- **FR-008**: Abrir y cerrar lista, álbum o artista (y Favoritas) DEBE deslizar y fundir según DEC-28 `pulido_2026_12.entrar_a_lista`. Biblioteca y el fundido entre pestañas de la barra NO cambian.
- **FR-009**: Repetir y aleatorio DEBEN pulsar al tocar, cambiar su color con transición y vibrar ligeramente; el «1» de repetir una DEBE aparecer con escala y fundido (DEC-28 `pulido_2026_12.repetir_aleatorio`).
- **FR-010**: Cambiar de chip en Biblioteca DEBE fundir el contenido con desplazamiento hacia el lado del chip nuevo, y el chip activo cambiar de fondo con transición (DEC-28 `pulido_2026_12.chips`). Cada pestaña conserva su posición y su abecedario.
- **FR-011**: La canción actual DEBE llevar el indicador de barras de DEC-36 en la cola, Biblioteca · Canciones, listas, Favoritas, álbum, artista y Buscar (resultados y recientes); solo esa fila; anima solo mientras suena; en pausa, quieto a media altura.
- **FR-012**: Con reducir movimiento, TODO lo anterior DEBE ser instantáneo o un fundido de ≤ 100 ms, sin desplazamiento ni escala.
- **FR-013**: Toda animación de estado DEBE poder interrumpirse y seguir desde su valor actual.
- **FR-014**: Las animaciones NO DEBEN romper el arrastre de la cola (DEC-24), los gestos de DEC-04, el cierre deslizando (DEC-35) ni detener la música (INV-11).
- **FR-015**: Las animaciones NO DEBEN hacer que las listas vayan a saltos con la biblioteca grande (2 000 canciones) en una compilación de perfil.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: En las 7 pantallas de DEC-36, la fila de la canción actual lleva barras en 10 de 10 revisiones y ninguna otra fila las lleva.
- **SC-002**: Con «Quitar animaciones» activado, 0 animaciones de esta tarea desplazan o escalan algo.
- **SC-003**: Cambiar cualquier tiempo de movimiento requiere editar una sola línea.
- **SC-004**: Ninguna animación de interfaz pasa de 300 ms por elemento, salvo las dos excepciones del grafo (corazón ≈ 450 ms + ráfaga 600 ms y colores de Reproduciendo 400 ms) y la carátula (350 ms) que DEC-28 fija.
- **SC-005**: En la compilación de perfil con 2 000 canciones, desplazar Biblioteca con la canción actual visible no se nota a saltos.
- **SC-006**: Reordenar la cola, cerrar con gesto y cambiar de canción deslizando funcionan igual que antes en 10 de 10 intentos.

## Supuestos

- Los valores son los de DEC-28 `pulido_2026_12`; donde la tarea los aclara (p. ej. «el tope de 300 ms es por elemento») se sigue la tarea.
- Reproduciendo ya crece desde la mini tarjeta (transformación de contenedor de la tarea 02): se ajustan tiempos, no se rehace.
- «Canción borrada» es borrar del teléfono desde el menú (DEC-08): la fila sale de las listas donde estaba; ese borrado no tiene «Deshacer» (lo decide el sistema).
- Buscar: la fila actual lleva barras en el color primario aunque su título no cambia de color (confirmado por Brian); se anota en el reporte.
- Inicio no está en la lista de DEC-36 y no lleva barras.
