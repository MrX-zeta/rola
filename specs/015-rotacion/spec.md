# Especificación: Rotación del teléfono

**Carpeta**: `specs/015-rotacion`

**Creada**: 2026-12-09

**Estado**: Borrador

**Tarea**: `ai/handoff/siguiente.md` · Tarea 16, Partes B y C · Grafo 1.23.0

**Entrada**: «Girar el teléfono no pierde nada: la pestaña, la lista abierta, la posición del scroll, las hojas, la cola, las letras, el texto de Buscar, los diálogos y la página del onboarding quedan igual. La música sigue sonando sin cortes ni reinicios. Las animaciones de entrada (cascada de listas, onboarding, barras «sonando») no se repiten al girar. Con «Quitar animaciones» tampoco aparece ninguna.»

**Referencias del grafo**: DEC-38 (rotación), DEC-28 (movimiento: cascada, onboarding, capas), DEC-36 (barras «sonando»), DEC-03 (pestañas y pila), DEC-27 (estilo plano y bento), INV-04 (tokens), INV-06 (accesibilidad y reducir movimiento), INV-11 (la música no se detiene por la interfaz). Pantallas: SCR-02 a SCR-05, SCR-10, SCR-20 a SCR-26, SCR-30 a SCR-33, SCR-40, SCR-50 a SCR-55, SCR-60 a SCR-63, SCR-70 a SCR-75. No hay Figma horizontal: el diseño horizontal se propone aquí y se revisa con capturas (tarea 16, Parte C).

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia 1 · Giro el teléfono y todo sigue donde estaba (Prioridad: P1)

Estoy en Rola, con algo abierto: un álbum desde Biblioteca, el menú de una canción, la hoja para añadir a una lista, la cola, la letra leída a mano, Buscar con texto o una página del onboarding. Giro el teléfono. Al terminar el giro veo lo mismo: la misma pestaña marcada, la misma pantalla y el mismo lugar del scroll, con el menú, la hoja o el diálogo todavía abiertos.

**Por qué esta prioridad**: perder lo que uno estaba haciendo al girar es el fallo que motiva la tarea (DEC-38).

**Prueba independiente**: abrir cada estado de la lista, girar y volver a girar; comparar con lo que había antes.

**Escenarios de aceptación**:

1. **Dado** un álbum, artista o lista abierto desde Biblioteca, **cuando** giro, **entonces** la barra sigue marcando Biblioteca y al tocarla vuelvo a la raíz de Biblioteca.
2. **Dado** el menú ⋮ de una canción, álbum, artista o lista abierto, **cuando** giro, **entonces** sigue abierto con las mismas opciones.
3. **Dada** la hoja «Añadir a una lista» abierta para una canción, **cuando** giro, **entonces** sigue abierta para esa canción; y si desde ella elegí «Nueva lista», al crearla después del giro la canción se agrega a la lista nueva.
4. **Dada** la letra en la que me desplacé a mano (sin seguir), **cuando** giro, **entonces** no vuelve de golpe a la línea activa; vuelve a seguir sola, como siempre, después de unos segundos sin tocar.
5. **Dados** la pestaña y el scroll de Biblioteca, el texto de Buscar, la cola y su scroll, las hojas (ordenar, temporizador, tema, agregar canciones con lo marcado, opciones de letra, cambiar letra), los diálogos (crear, renombrar o borrar lista, borrar letras) y la página del onboarding, **cuando** giro, **entonces** quedan igual (comprobado en la auditoría; no deben romperse).
6. **Dado** que arrastro una fila de la cola o el buscador de la barra de avance, **cuando** giro a mitad del gesto, **entonces** el gesto se cancela sin cambiar nada (permitido).

---

### Historia 2 · La música no se entera del giro (Prioridad: P1)

Suena una canción. Giro el teléfono varias veces. La canción no se corta, no vuelve al principio y no cambia; la cola y los modos (aleatorio, repetir, temporizador) quedan igual.

**Por qué esta prioridad**: INV-11; un reproductor que se reinicia al girar no sirve.

**Prueba independiente**: con música sonando, girar; comparar la canción actual y la posición antes y después.

**Escenarios de aceptación**:

1. **Dada** una canción sonando, **cuando** giro, **entonces** sigue siendo la misma canción y la posición sigue avanzando desde donde iba.
2. **Dada** la música en pausa, **cuando** giro, **entonces** sigue en pausa en la misma posición.

---

### Historia 3 · Las animaciones de entrada no se repiten (Prioridad: P2)

Abro Inicio o busco algo: las filas entran en cascada. Giro: las filas ya están ahí, sin volver a entrar. En el onboarding, la vista 1 abre su abanico y la 3 tacha el wifi; al girar quedan en su estado final. Con «Quitar animaciones» nunca aparece ninguna entrada.

**Por qué esta prioridad**: una animación que se repite sin motivo se siente como un fallo, pero no se pierde nada.

**Prueba independiente**: entrar a cada pantalla, esperar a que termine la entrada, girar y mirar el primer cuadro.

**Escenarios de aceptación**:

1. **Dada** la cascada de Inicio, Buscar o Biblioteca ya terminada, **cuando** giro, **entonces** las filas aparecen en su lugar sin cascada.
2. **Dada** la entrada de la vista 1 o 3 del onboarding ya terminada, **cuando** giro, **entonces** la ilustración aparece en su estado final.
3. **Dado** que salgo de Inicio a otra pestaña y vuelvo, o paso a otra vista del onboarding y vuelvo, **entonces** la entrada se repite como hoy (solo el giro deja de repetirla).
4. **Dado** «Quitar animaciones» encendido, **cuando** entro o giro, **entonces** nada entra animado.
5. **Dadas** las barras «sonando», **cuando** giro, **entonces** siguen moviéndose si suena (no tienen entrada; su bucle continúa).

---

### Historia 4 · En horizontal todo se ve y se puede usar (Prioridad: P2)

Uso Rola con el teléfono acostado. Reproduciendo muestra la carátula a la izquierda y el título, artista, barra de avance, controles y acciones a la derecha. La cola y la letra llenan el ancho. La barra de navegación y la mini tarjeta siguen abajo, más bajas si hace falta. Ninguna lista, botón ni el abecedario queda tapado por la barra, el recorte de la cámara o las barras del sistema. El onboarding y el permiso muestran la ilustración a un lado y el texto con los botones al otro (o se desplazan si no caben), con los puntos y «Empezar» siempre a la vista.

**Por qué esta prioridad**: girar sin perder estado sirve de poco si la pantalla horizontal está rota (la auditoría encontró la carátula desbordada y el permiso cortado).

**Prueba independiente**: capturas en horizontal de cada pantalla, en oscuro y claro, revisadas contra esta lista.

**Escenarios de aceptación**:

1. **Dado** Reproduciendo en horizontal, **entonces** la carátula es cuadrada, a la izquierda, con el alto disponible menos márgenes, y a la derecha caben título, artista, «Añadir a una lista», barra, controles, temporizador y cola, sin encimarse.
2. **Dadas** la cola y la letra en horizontal, **entonces** llenan el ancho y se cierran deslizando hacia abajo igual que en vertical.
3. **Dada** cualquier pantalla con barra de navegación en horizontal, **entonces** el último elemento de la lista se puede llevar por encima de la barra y la mini tarjeta.
4. **Dado** el abecedario de Biblioteca en horizontal, **entonces** se puede tocar cualquier letra (cabe o se ajusta al alto).
5. **Dado** Inicio en horizontal, **entonces** las carátulas mantienen su proporción.
6. **Dado** el onboarding o el permiso en horizontal, **entonces** los puntos y el botón principal se ven sin desplazarse, y el texto completo se puede leer.
7. **Dado** un recorte de cámara en el lado izquierdo o derecho, **entonces** ningún texto ni botón queda debajo.

### Casos límite

- Girar mientras se cierra o abre una capa (Reproduciendo, cola, letra): termina en un estado coherente (abierta o cerrada), sin quedar a medias.
- Girar con el menú ⋮ de una fila que ya no está visible tras el giro: el menú se abre anclado donde quede la fila o, si no existe, no se abre.
- Girar con la hoja «Añadir a una lista» abierta para canciones que se borraron mientras tanto: la hoja puede cerrarse sin error.
- Girar con el teclado abierto en Buscar: el texto se conserva; el teclado puede cerrarse.
- Girar con un aviso «Deshacer» en pantalla: puede desaparecer (el aviso no es parte del estado que se conserva).
- Girar varias veces seguidas rápido: el resultado final es el mismo que un solo giro.
- Proceso de la app cerrado por el sistema en segundo plano: lo que se conserva al girar también se conserva al volver (mismo mecanismo); no es objetivo de esta tarea probarlo.

## Requisitos *(obligatorio)*

### Requisitos funcionales

- **FR-001**: La orientación no se bloquea y la pantalla se recrea al girar (DEC-38); no se usa el atajo de manejar el giro a mano.
- **FR-002**: Tras girar en una pantalla hija (álbum, artista, lista, Ajustes y sus hijas), la barra de navegación marca la misma pestaña que antes, y tocarla funciona como antes del giro.
- **FR-003**: Los menús ⋮ (canción, álbum, artista, lista) que estaban abiertos siguen abiertos tras girar.
- **FR-004**: La hoja «Añadir a una lista» abierta sigue abierta con las mismas canciones; el destino pendiente de «Nueva lista» también se conserva.
- **FR-005**: En Letras, el estado «siguiendo / no siguiendo» se conserva; si no seguía, vuelve a seguir tras la misma pausa sin tocar de siempre.
- **FR-006**: En la hoja de agregar canciones se conserva la posición del scroll además de lo marcado.
- **FR-007**: Todo lo que la auditoría encontró conservado (pestaña y scroll de Biblioteca, texto de Buscar, cola, hojas, diálogos, página del onboarding, Ajustes) sigue conservándose; las pruebas lo cubren.
- **FR-008**: La reproducción no se pausa, no se reinicia y no cambia de canción al girar (INV-11).
- **FR-009**: Las entradas animadas (cascada de Inicio, Buscar y Biblioteca; entrada de las vistas 1 y 3 del onboarding) no se repiten al girar si ya se mostraron; sí se repiten al volver a la pantalla o a la vista, como hoy.
- **FR-010**: Con «Quitar animaciones», ninguna entrada se anima, ni al entrar ni al girar.
- **FR-011**: Reproduciendo en horizontal: carátula cuadrada a la izquierda; a la derecha, título, artista, «Añadir a una lista», barra de avance, controles, temporizador y cola. El corazón y el chip «Letra» siguen sobre la carátula. El deslizar de la carátula y el cerrar deslizando funcionan igual.
- **FR-012**: La cola y la letra llenan el ancho en horizontal; en la letra caben varias líneas y los controles siguen accesibles.
- **FR-013**: Barra de navegación y mini tarjeta abajo en horizontal, con el alto mínimo que respete objetivos de 48 dp (INV-06); el contenido de todas las pantallas respeta las barras del sistema y el recorte de pantalla a los lados.
- **FR-014**: Las listas de Biblioteca, álbum, artista, lista, Buscar, Ajustes y sus hijas, e Inicio, reutilizan su diseño en horizontal; ningún elemento queda tapado por la barra o la mini tarjeta, el abecedario se puede usar y las carátulas de Inicio no se deforman.
- **FR-015**: Onboarding y permiso en horizontal: ilustración a un lado y texto con botones al otro; si no cabe, el texto se desplaza; los puntos del onboarding y su botón principal siempre visibles.
- **FR-016**: Todo lo nuevo usa los tokens del tema (INV-04) y textos de `strings.xml`; sin dependencias nuevas.
- **FR-017**: Fuera de alcance: tabletas, plegables, riel de navegación lateral, rediseñar el widget.

### Entidades clave

- **Estado de pantalla conservable**: lo que el usuario ve y debe volver igual tras recrear la pantalla (pestaña dueña, menú o hoja abierta y su objetivo, seguimiento de la letra, scroll).
- **Marca «entrada ya mostrada»**: dice si una entrada animada ya ocurrió en esta visita a la pantalla; sobrevive al giro y se borra al salir de la pantalla.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: En los 20 estados de la auditoría, girar dos veces deja la pantalla igual que antes (0 diferencias en pestaña, pantalla, hojas, diálogos, texto y scroll, salvo los gestos cancelables).
- **SC-002**: En 10 giros seguidos con música sonando, la canción no cambia y la posición nunca retrocede.
- **SC-003**: Tras girar con la entrada ya terminada, el primer cuadro muestra las filas e ilustraciones en su estado final (0 entradas repetidas).
- **SC-004**: En horizontal, en las capturas de Reproduciendo, cola, letras, Biblioteca, Buscar, Ajustes y las tres vistas del onboarding, ningún texto o botón queda cortado o tapado, y todos los objetivos táctiles miden al menos 48 dp.
- **SC-005**: Las suites de pruebas unitarias, de interfaz y de lint pasan completas.

## Supuestos

- El teléfono de referencia es el del emulador (411 × 891 dp; en horizontal, 891 × 411) y el Redmi de Brian; tabletas y plegables quedan fuera.
- El aviso «Deshacer» puede perderse al girar; no es estado de pantalla.
- Los gestos a medias (arrastrar en la cola, buscar en la barra, deslizar la carátula o cerrar una capa) se cancelan al girar.
- Lo que hoy ya se conserva se mantiene con el mismo mecanismo; solo se tocan los estados que la auditoría encontró perdidos.
- El diseño horizontal lo propone esta tarea; la sesión de diseño lo revisa con capturas y, si hace falta, lo dibuja después en Figma.
