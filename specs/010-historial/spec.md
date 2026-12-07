# Especificación: Borrar historial y tope

**Carpeta**: `specs/010-historial`

**Creada**: 2026-12-05

**Estado**: Borrador

**Tarea**: `ai/handoff/siguiente.md` · Tarea 11 · Parte A · Grafo 1.15.0

**Entrada**: «En Ajustes › Biblioteca hay una fila «Borrar historial». Al tocarla se borra al instante lo que escuché hace poco y los conteos de reproducciones, y sale un aviso «Historial borrado» con «Deshacer». Si pulso «Deshacer» a tiempo, todo vuelve. Mis favoritas, listas, cola y letras no cambian. El historial guarda como máximo mis últimas 5 000 reproducciones; al pasar de ahí se van borrando las más viejas.»

**Referencias del grafo**: decisión DEC-32 (borrar historial y tope; estado «propuesto», la tarea 11 la manda construir); tabla TBL-HISTORY (`play_history`); DEC-30 (Inicio usa el historial: «Escuchado hace poco» y «Tu más escuchada»); DEC-09 (todo aviso se muestra); pantallas SCR-70 (Ajustes, `figma_nodo` 40:1674 / claro 51:5129; fila nueva 117:3520 / claro 117:3532) y SCR-71 (patrón de quitar con «Deshacer»); invariantes INV-04, INV-05, INV-06. Ante cualquier duda manda el nodo del grafo y, en lo visual, Figma.

## Aclaraciones

### Sesión 2026-12-05

Propuestas de la tarea 11 (Paso A2), confirmadas por Brian.

- P: ¿Se pide confirmación antes de borrar? → R: no; el aviso con «Deshacer» es la red de seguridad, como SCR-71 (FR-002).
- P: ¿Cuánto dura el aviso y qué pasa al agotarse? → R: lo normal de los avisos de la app (DEC-09); al agotarse no hay vuelta atrás (FR-003, FR-005).
- P: ¿Dónde se guarda lo borrado para «Deshacer»? → R: solo en memoria mientras el aviso está visible; si la app se cierra, se pierde (FR-005).
- P: ¿Qué pasa con el historial ya vacío? → R: la fila hace lo mismo y el aviso sale igual (FR-007).
- P: ¿Cómo se ve Inicio tras borrar? → R: como la primera vez (SCR-11), el estado sin historial que ya existe: sin «Escuchado hace poco» ni «Tu más escuchada» (FR-008).
- P: ¿Cuándo se aplica el tope de 5 000? → R: al registrar una reproducción, no en un trabajo aparte (FR-009).
- P: ¿Cambia la base de datos? → R: no, si no hace falta; si hiciera falta, migración automática (la base está en v3) (Supuestos).

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia 1 · Borrar el historial (Prioridad: P1)

Quiero empezar de cero con lo que escuché: desde Ajustes borro «Escuchado hace poco» y los conteos con un toque, y si me equivoco lo recupero con «Deshacer».

**Por qué esta prioridad**: es la función que pide la tarea; sin ella no hay forma de limpiar el historial.

**Prueba independiente**: con historial lleno, tocar «Borrar historial» y ver en Inicio el estado sin historial; repetir y pulsar «Deshacer» y ver que Inicio vuelve a estar igual que antes.

**Escenarios de aceptación**:

1. **Dado** que tengo canciones en «Escuchado hace poco», **cuando** toco «Borrar historial» en Ajustes › Biblioteca, **entonces** el historial se borra al instante, sin pedir confirmación, y aparece el aviso «Historial borrado» con «Deshacer».
2. **Dado** que acabo de borrar el historial y el aviso sigue visible, **cuando** pulso «Deshacer», **entonces** el historial y los conteos vuelven exactamente como estaban.
3. **Dado** que borré el historial, **cuando** el aviso se cierra sin pulsar «Deshacer», **entonces** ya no se puede recuperar.
4. **Dado** que borré el historial, **cuando** abro Inicio, **entonces** se ve como la primera vez (SCR-11): sin «Escuchado hace poco» ni «Tu más escuchada».
5. **Dado** que tengo favoritas, listas, una cola y letras guardadas, **cuando** borro el historial, **entonces** ninguna de ellas cambia y lo que suena no se detiene.
6. **Dado** que el historial ya está vacío, **cuando** toco «Borrar historial», **entonces** la fila responde igual y sale el aviso «Historial borrado».

---

### Historia 2 · Tope de 5 000 reproducciones (Prioridad: P2)

Quiero que el historial no crezca sin fin: guarda solo mis últimas 5 000 reproducciones.

**Por qué esta prioridad**: protege el espacio y la velocidad a largo plazo, sin que el usuario haga nada.

**Prueba independiente**: con 5 000 reproducciones guardadas, registrar una más y comprobar que siguen siendo 5 000 y que se fue la más vieja.

**Escenarios de aceptación**:

1. **Dado** que hay 5 000 reproducciones guardadas, **cuando** se registra una nueva, **entonces** quedan 5 000 y se borra la más vieja.
2. **Dado** que hay menos de 5 000, **cuando** se registra una nueva, **entonces** no se borra ninguna.

---

### Casos límite

- La app se cierra mientras el aviso está visible: lo borrado ya no se puede recuperar.
- Se pulsa «Borrar historial» dos veces seguidas: el segundo aviso reemplaza al primero; «Deshacer» del segundo recupera lo que había antes del segundo borrado (nada, si ya estaba vacío).
- Se registra una reproducción mientras el aviso está visible y luego se pulsa «Deshacer»: vuelve lo borrado y se conserva la nueva.
- No se puede borrar (disco lleno o base ocupada): el historial queda como estaba y sale «No se pudo borrar el historial», sin «Deshacer».
- Una canción del historial ya no existe en el teléfono: se borra y se recupera igual que las demás; Inicio la sigue omitiendo como hoy.

## Requisitos *(obligatorio)*

### Requisitos funcionales

- **FR-001**: Ajustes DEBE mostrar en la sección BIBLIOTECA, después de «Carpeta de letras», la fila «Borrar historial» con ícono de bote, sin flecha, y el subtítulo «Quita «Escuchado hace poco» y los conteos» (DEC-32; Figma 117:3520 / 117:3532).
- **FR-002**: Al tocar la fila, el sistema DEBE borrar al instante y sin diálogo todas las reproducciones guardadas.
- **FR-003**: Tras borrar, el sistema DEBE mostrar el aviso «Historial borrado» con la acción «Deshacer», con la duración normal de los avisos de la app (DEC-09).
- **FR-004**: «Deshacer», pulsado mientras el aviso está visible, DEBE devolver todas las reproducciones borradas con sus fechas originales.
- **FR-005**: Al cerrarse el aviso, o al cerrarse la app, lo borrado DEBE dejar de poder recuperarse.
- **FR-006**: Borrar el historial NO DEBE cambiar favoritas, listas, cola, letras ni la reproducción en curso.
- **FR-007**: Con el historial vacío, la fila DEBE seguir visible y responder con el mismo aviso.
- **FR-008**: Inicio DEBE reflejar el borrado y la recuperación sin reiniciar la app: tras borrar se ve como la primera vez (SCR-11), sin «Escuchado hace poco» ni «Tu más escuchada»; todo de vuelta tras «Deshacer» (DEC-30).
- **FR-009**: El historial DEBE guardar como máximo las 5 000 reproducciones más recientes; al registrar una nueva que pase el tope, se borran las más viejas en ese mismo momento.
- **FR-010**: La fila DEBE cumplir INV-06: objetivo táctil ≥ 48 dp, contraste ≥ 4.5:1, el ícono es decorativo y la fila se anuncia con su título y subtítulo.
- **FR-011**: La fila DEBE usar los colores, tipografía y formas del tema, en oscuro y en claro (INV-04).

### Entidades clave

- **Reproducción**: una canción que sonó (canción y momento). Alimenta «Escuchado hace poco» y los conteos.
- **Borrado pendiente**: las reproducciones borradas, guardadas solo en memoria mientras el aviso está visible, para «Deshacer».

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: Borrar el historial toma 1 toque y el aviso aparece en menos de 1 s.
- **SC-002**: «Deshacer» devuelve el 100 % de las reproducciones borradas con sus fechas.
- **SC-003**: Tras borrar, favoritas, listas, cola y letras quedan sin ningún cambio.
- **SC-004**: El historial nunca tiene más de 5 000 reproducciones, y siempre son las más recientes.
- **SC-005**: La fila coincide con Figma en contenido y tokens, en oscuro y en claro.

## Supuestos

- La regla de cuándo se registra una reproducción no cambia (TBL-HISTORY: ≥ 30 s o hasta el final si dura menos).
- El aviso reutiliza el aviso de la app con acción, como en «Letras descargadas» (SCR-71).
- «Deshacer» no sobrevive al cierre de la app; es aceptable porque el aviso dura pocos segundos.
- Si no hace falta, no se cambia el esquema de la base de datos; si hiciera falta, la migración es automática (la base está en v3).
