# Especificación: Onboarding animado

**Carpeta**: `specs/014-onboarding-animado`

**Creada**: 2026-12-06

**Estado**: Borrador

**Tarea**: `ai/handoff/siguiente.md` · Tarea 15, Parte B · Grafo 1.21.0

**Entrada**: «Las tres pantallas de bienvenida cobran vida mientras están a la vista. 1) En «Tu música, sin vueltas» las tres carátulas se abren en abanico y el botón de play aparece con un pequeño rebote; al deslizar entre pantallas, las carátulas se mueven a distinta velocidad. 2) En «Canta al ritmo» la letra avanza como en una canción real, línea por línea, y el cronómetro cuenta los segundos. 3) En «Funciona sin internet» el ícono de wifi se tacha dibujando la raya y luego aparece la tarjeta del interruptor, que queda apagado. Con «Quitar animaciones» cada pantalla se ve ya en su estado final.»

**Referencias del grafo**: DEC-28 (en especial `detalles.onboarding_animado`, que trae cada valor), DEC-18 (onboarding y permisos), INV-06 (reducir movimiento, accesibilidad), INV-11 (la música no se detiene). Pantallas: SCR-02 Bienvenida (Figma 22:276 / claro 51:1848), SCR-03 Letras (22:323 / 51:1895), SCR-04 Sin conexión (22:383 / 51:1955). Ante cualquier duda manda el nodo del grafo; lo visual del estado final, Figma (INV-08).

## Aclaraciones

### Sesión 2026-12-06

DEC-28 `onboarding_animado` y las propuestas de la tarea 15 se aceptan tal cual; no quedaron dudas que cambien el alcance.

- P: ¿Qué vista anima? → R: solo la página actual del pager, no la vecina que se ve a medias al deslizar; la entrada se repite cada vez que vuelve a ser la actual; los bucles (letra y cronómetro) se detienen al salir y no consumen nada fuera de pantalla.
- P: ¿Dónde viven los valores? → R: en el objeto de movimiento del sistema de diseño, con nombre: abanico con resorte de `dampingRatio` ≈ 0.6, laterales a ±10° (ver abajo) y unos dp hacia afuera, ≈ 500 ms; paralaje con factor distinto por carátula, calculado con el desplazamiento del pager leído al dibujar; letra cada ≈ 2.2 s, resorte de ≈ 400 ms, opacidades por distancia (ver abajo); cronómetro desde 1:24 cada segundo con fuente mono; wifi: círculo 0.9→1 en 200 ms, raya de ≈ 450 ms tras 150 ms, tarjeta con subida de 12 dp y fundido de 250 ms.
- P: ¿Qué letra se usa? → R: las cuatro líneas del diseño más tres o cuatro inventadas (originales, en español, sin versos de canciones reales); al llegar a la última, la lista se funde y vuelve a la primera.
- P: ¿Cómo se dibuja la raya del wifi? → R: el ícono y la raya como dos trazos separados (el recurso `wifi_off` actual es un solo dibujo): si hace falta, un recurso nuevo solo con los arcos y la raya dibujada con su progreso animado; en el estado final coincide con el ícono de Figma. Sin librerías de animación nuevas.
- P: El abanico de DEC-28 pide laterales a ±8°, pero Figma 22:301 los gira ±10° (y el código actual también). ¿Cuál manda? → R: el estado final es idéntico a Figma (tarea 15 e INV-08): ±10°. Se anota en el reporte para que la sesión de diseño corrija DEC-28.
- P: DEC-28 pide opacidad 1 / 0.6 / 0.35 por distancia «como Figma», pero Figma 22:358 es asimétrico: la anterior a 0.6, la siguiente a 1 (en el color secundario), la de dos después a 0.4. ¿Cuál se usa? → R: los valores de Figma, con signo: activa en el color primario; +1 → 1; −1 → 0.6; dos o más líneas de distancia → 0.4. Así el estado final coincide con el diseño; se anota en el reporte.
- P: ¿Hace falta un recurso nuevo para los arcos del wifi? → R: no: el código ya dibuja los arcos (`ic_wifi`) y la raya como trazos separados; solo se anima el progreso de la raya.
- P: ¿Qué se ve con «Quitar animaciones»? → R: cada vista en su estado final: sin abanico, paralaje, bucles ni raya animada; la raya ya dibujada, la letra en la línea resaltada del diseño y el cronómetro en 1:24 fijo.
- P: ¿Qué anuncian los lectores de pantalla? → R: el texto de las vistas no cambia; la letra animada y el cronómetro son decorativos (sin descripción) y no anuncian cambios cada segundo.
- P: ¿Cómo se cuida el rendimiento? → R: los valores animados se leen al dibujar; las filas de la letra no recomponen toda la pantalla cada 2 s.

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia 1 · La bienvenida se presenta con vida (Prioridad: P1)

Abro Rola por primera vez. En «Tu música, sin vueltas» las tres carátulas, que empiezan juntas, se abren en abanico y el botón de reproducir aparece con un pequeño rebote. Cuando deslizo hacia la siguiente vista, cada carátula se mueve a una velocidad distinta, como si estuvieran a distintas profundidades.

**Por qué esta prioridad**: es lo primero que ve cualquier persona que instala la app.

**Prueba independiente**: desinstalar, abrir la app y mirar la primera vista; deslizar despacio a la segunda y volver.

**Escenarios de aceptación**:

1. **Dado** que se abre la bienvenida por primera vez, **cuando** aparece la primera vista, **entonces** las carátulas se abren en abanico, el botón de reproducir entra con un rebote al final y todo queda exactamente como en Figma 22:276 (51:1848 en claro).
2. **Dado** que estoy en la primera vista, **cuando** arrastro hacia la segunda, **entonces** las tres carátulas se desplazan a distinta velocidad siguiendo al dedo, y si suelto sin cambiar de vista vuelven a su sitio.
3. **Dado** que volví a la primera vista desde la segunda, **cuando** queda como la vista actual, **entonces** el abanico se vuelve a abrir.

---

### Historia 2 · La letra avanza como en una canción (Prioridad: P1)

En «Canta al ritmo» la línea resaltada de la letra pasa a la siguiente cada pocos segundos, la lista sube y las líneas anteriores y lejanas se ven más tenues. El cronómetro de la tarjeta cuenta los segundos desde 1:24. Al llegar a la última línea, la letra se funde y empieza de nuevo.

**Por qué esta prioridad**: muestra la función que distingue a Rola (letras sincronizadas).

**Prueba independiente**: quedarse en la segunda vista unos 20 segundos y observar la letra y el cronómetro.

**Escenarios de aceptación**:

1. **Dado** que la segunda vista es la actual, **cuando** pasa el tiempo, **entonces** la línea resaltada avanza una línea cada ≈ 2.2 s, la lista se desplaza con suavidad y el cronómetro avanza un segundo cada segundo.
2. **Dado** que la letra llegó a su última línea, **cuando** toca avanzar, **entonces** la lista se funde y vuelve a la primera línea sin un salto brusco.
3. **Dado** que deslicé a otra vista, **cuando** la segunda deja de ser la actual, **entonces** la letra y el cronómetro se detienen; al volver, empiezan otra vez desde el inicio.

---

### Historia 3 · Sin internet se entiende de un vistazo (Prioridad: P2)

En «Funciona sin internet» el círculo del wifi aparece, la raya que lo tacha se dibuja de arriba hacia abajo y después sube la tarjeta del interruptor de letras en línea, que queda apagado.

**Por qué esta prioridad**: refuerza el mensaje de la vista, pero es la última y la más corta.

**Prueba independiente**: llegar a la tercera vista con «Siguiente» y mirar la secuencia.

**Escenarios de aceptación**:

1. **Dado** que la tercera vista pasa a ser la actual, **cuando** se muestra, **entonces** el círculo entra, la raya se dibuja y luego aparece la tarjeta del interruptor, en ese orden.
2. **Dado** que terminó la secuencia, **cuando** la miro, **entonces** el wifi tachado y la tarjeta son idénticos a Figma 22:383 (51:1955 en claro) y el interruptor está apagado.

---

### Historia 4 · Con «Quitar animaciones» todo está quieto (Prioridad: P1)

Tengo activado «Quitar animaciones» en el sistema. La bienvenida se ve desde el primer cuadro en su estado final: carátulas abiertas, letra en la línea resaltada del diseño, cronómetro en 1:24 fijo y wifi ya tachado con la tarjeta visible.

**Por qué esta prioridad**: es obligatorio (INV-06) y protege a quien se marea con el movimiento.

**Prueba independiente**: activar «Quitar animaciones», desinstalar, abrir y recorrer las tres vistas.

**Escenarios de aceptación**:

1. **Dado** que «Quitar animaciones» está activo, **cuando** aparece cualquiera de las tres vistas, **entonces** se ve en su estado final desde el primer cuadro, sin abanico, paralaje, bucles ni raya animada.
2. **Dado** que «Quitar animaciones» está activo, **cuando** pasan 10 segundos en la segunda vista, **entonces** la letra y el cronómetro no cambian.

---

### Casos límite

- Deslizar rápido de la primera a la tercera vista: solo anima la vista que queda como actual; la vecina que se ve a medias durante el gesto no empieza su animación.
- Pulsar «Siguiente» u «Omitir» a media animación: la navegación responde al instante; la animación no la retrasa ni la bloquea.
- Letra del sistema muy grande: la ilustración se encoge para caber (como hoy) y la letra animada no se sale de su tarjeta.
- La app pasa a segundo plano en la segunda vista: los bucles no siguen trabajando fuera de pantalla.
- TalkBack: el texto de las vistas no cambia; la letra animada y el cronómetro son decorativos y no se anuncian.
- Si hay música sonando (por ejemplo, con un widget), nada de la bienvenida la detiene (INV-11).

## Requisitos *(obligatorio)*

### Requisitos funcionales

- **FR-001**: Cada vista anima solo mientras es la página actual; la entrada se repite cada vez que vuelve a ser la actual y los bucles se detienen al salir (DEC-28 `onboarding_animado.cuando`).
- **FR-002**: En la vista 1, las carátulas arrancan apiladas y se abren en abanico con un resorte de rebote leve (laterales a ±10° como Figma y desplazadas unos dp hacia afuera, ≈ 500 ms); la del frente escala de 0.94 a 1; el botón de reproducir entra al final con un pequeño rebote. Sin movimiento continuo.
- **FR-003**: En la vista 1, al deslizar entre vistas cada carátula se desplaza con un factor distinto respecto al dedo (paralaje), y vuelve a su sitio si el gesto se cancela.
- **FR-004**: En la vista 2, la línea resaltada avanza cada ≈ 2.2 s; la lista se desplaza con resorte (≈ 400 ms); la activa en el color primario; la siguiente con opacidad 1, la anterior 0.6 y las de dos o más líneas de distancia 0.4 (como Figma 22:358).
- **FR-005**: En la vista 2, la letra usa las cuatro líneas del diseño más tres o cuatro líneas originales inventadas, en español, que no sean versos de canciones reales; al llegar a la última, la lista se funde y vuelve a la primera.
- **FR-006**: En la vista 2, el cronómetro empieza en 1:24 y avanza un segundo cada segundo, con la fuente mono del tema para que no baile.
- **FR-007**: En la vista 3, el círculo del wifi entra escalando de 0.9 a 1 (200 ms); tras 150 ms la raya diagonal se dibuja de arriba hacia abajo (≈ 450 ms); después la tarjeta del interruptor sube 12 dp con fundido (250 ms). El interruptor queda apagado.
- **FR-008**: El estado final de cada vista es idéntico a su nodo de Figma, en oscuro y en claro.
- **FR-009**: Con «Quitar animaciones», cada vista está en su estado final desde el primer cuadro: carátulas abiertas, letra en la línea resaltada del diseño, cronómetro en 1:24 fijo, raya dibujada y tarjeta visible.
- **FR-010**: La letra animada y el cronómetro son decorativos: no se anuncian a los lectores de pantalla ni cambian el texto accesible de la vista.
- **FR-011**: «Omitir», «Siguiente», «Empezar», el deslizar horizontal, el indicador de página, Atrás y el paso a Permisos se comportan igual que antes (DEC-18).
- **FR-012**: Los valores de cada animación tienen nombre propio en el objeto de movimiento del sistema de diseño; ninguna pantalla trae números de movimiento sueltos.
- **FR-013**: La animación no hace trabajo mientras la vista no está en pantalla, y el avance de la letra no vuelve a construir toda la vista cada vez que cambia de línea.

### Entidades clave

- **Letra de ejemplo**: lista ordenada de líneas (las cuatro del diseño y tres o cuatro inventadas) con una línea resaltada en el estado final (la segunda, como en Figma).
- **Cronómetro de ejemplo**: segundos desde 1:24 (84 s), mostrados como m:ss.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: En las tres vistas, la captura del estado final coincide con Figma en oscuro y en claro (revisión con `design-critique` sin diferencias de posición, tamaño o color).
- **SC-002**: En la vista 2, tras 10 s como vista actual, la línea resaltada avanzó 4 veces (±1) y el cronómetro marca 1:34 (±1 s).
- **SC-003**: Al dejar la vista 2, la letra y el cronómetro no cambian más mientras no vuelva a ser la actual.
- **SC-004**: Con «Quitar animaciones», el primer cuadro de cada vista es igual a su estado final.
- **SC-005**: La secuencia de la vista 3 termina en menos de 1.2 s desde que pasa a ser la actual.
- **SC-006**: El onboarding completo (Omitir, Siguiente, Empezar, deslizar, Atrás) sigue llevando a Permisos igual que antes; las pruebas existentes del onboarding pasan sin cambios en lo que comprueban.

## Supuestos

- Las duraciones de ≈ 500 ms del abanico y ≈ 450 ms de la raya superan el tope general de 300 ms de DEC-28 porque `onboarding_animado` las fija expresamente para esta pantalla, que no responde a una acción del usuario sino que presenta la app.
- La entrada actual de la primera ilustración (fundido y escala al primer cuadro, `arranque_en_primer_cuadro`) se sustituye por el abanico en la vista 1.
- «Vista actual» es la página donde el pager se asienta; durante el arrastre sigue siendo actual la de origen hasta que el pager cambia de página.
- Las líneas inventadas viven en `strings.xml` como el resto de textos.
- No hacen falta librerías nuevas: todo se construye con las herramientas de animación que ya usa la app.
