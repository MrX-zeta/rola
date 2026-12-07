# Especificación: Experiencia y cierre

**Carpeta**: `specs/012-experiencia`

**Creada**: 2026-12-06

**Estado**: Borrador

**Tarea**: `ai/handoff/siguiente.md` · Tarea 12 · Partes A a D · Grafo 1.17.0

**Entrada**: «1) Si el interruptor «Buscar letras en internet» está apagado, la opción «Cambiar letra» desaparece de las opciones de letra; al encenderlo vuelve. 2) Los tiempos totales de una lista, álbum o artista se muestran en horas y minutos: «19 h 34 min» en lugar de «1174 min»; con menos de una hora solo «32 min»; con horas exactas solo «2 h». 3) Las hojas de la cola y de las letras se cierran deslizando hacia abajo. 4) En Buscar el teclado no se abre solo; sale al tocar el campo. Con el campo vacío veo «Recientes»: las últimas canciones que reproduje desde Buscar, con un × para quitar cada una y «Borrar» para quitarlas todas, con aviso y «Deshacer».»

**Referencias del grafo**: DEC-11 (cambio del 2026-12-06: «Cambiar letra» oculto con LRCLIB apagado), DEC-34 (duración total), DEC-35 (cerrar hojas deslizando), DEC-04 (umbrales de gesto), DEC-24 (arrastre de la cola), DEC-33 y TBL-SEARCH-RECENTS (Buscar: recientes y teclado), DEC-30 (tocar una canción arma la cola), DEC-32 (patrón de aviso con «Deshacer»), DEC-09, INV-01, INV-06, INV-10, INV-11. Pantallas: SCR-60 (Letras), SCR-61 (Opciones de letra), SCR-52 (Cola), SCR-32 (Lista), SCR-24 (Álbum), SCR-40 (Buscar; recientes en Figma 123:3520 / 123:3618). Ante cualquier duda manda el nodo del grafo.

## Aclaraciones

### Sesión 2026-12-06

Propuestas A a D de la tarea, aceptadas tal cual; dudas confirmadas con Brian.

- P: ¿Cómo desaparece «Cambiar letra» con el interruptor apagado? → R: No se dibuja (ni atenuado ni con aviso); lo guardado se sigue mostrando; si el interruptor se enciende con la pantalla abierta, aparece sin cerrarla.
- P: ¿Dónde vive «Cambiar letra»? → R (Brian): en la fila de chips de Letras (SCR-60), único lugar donde existe; DEC-11 cita SCR-61 y se anota en el reporte.
- P: ¿Qué muestra un total de 0 s? → R (Brian): «1 min», como cualquier total menor a un minuto; una lista vacía sigue sin total.
- P: ¿Cómo están hechas hoy Cola y Letras? → R: no son `ModalBottomSheet`: son capas a pantalla completa dentro de Reproduciendo (aparecen deslizándose desde abajo) y no tienen gesto de cierre; se les agrega con las reglas de DEC-35.
- P: ¿El teclado se abre solo tras 600 ms? → R (Brian): no; sale solo al tocar el campo.
- P: ¿Dónde se guardan los recientes? → R: tabla `search_recents` (`media_id`, `played_at`) en la base local v4 con migración automática; no se guardan textos de búsqueda.

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia 1 · «Cambiar letra» solo cuando puede funcionar (Prioridad: P1)

Tengo apagado «Buscar letras en internet». Abro la letra guardada de una canción y no veo «Cambiar letra», así que no toco algo que solo me diría «Sin conexión».

**Por qué esta prioridad**: hoy el botón aparece y, al tocarlo, sale un aviso falso de «Sin conexión»; es un error visible.

**Prueba independiente**: con una letra de LRCLIB cuya duración difiere más de 2 s, alternar el interruptor y ver aparecer y desaparecer el botón.

**Escenarios de aceptación**:

1. **Dado** una letra de LRCLIB que cumple la regla de DEC-11 y el interruptor apagado, **cuando** abro Letras, **entonces** «Cambiar letra» no se dibuja (ni atenuado ni con aviso) y la letra se sigue mostrando.
2. **Dado** lo mismo con el interruptor encendido, **cuando** abro Letras, **entonces** «Cambiar letra» aparece como hoy.
3. **Dado** que Letras está abierta con el interruptor apagado, **cuando** el interruptor se enciende, **entonces** el botón aparece sin cerrar ni recargar la pantalla.
4. **Dado** el interruptor apagado, **entonces** nunca aparece el aviso «Sin conexión» por «Cambiar letra».

---

### Historia 2 · Duraciones totales legibles (Prioridad: P1)

Abro una lista larga y leo «19 h 34 min» en lugar de «1174 min».

**Por qué esta prioridad**: cambio pequeño y visible en varias pantallas.

**Prueba independiente**: una sola función de formato con pruebas de cada regla, y una lista de más de una hora en el emulador.

**Escenarios de aceptación**:

1. **Dado** una lista que suma 1 174 min, **cuando** la abro, **entonces** veo «19 h 34 min».
2. **Dado** un álbum de 32 min, **entonces** veo «32 min»; uno de 2 h justas, «2 h»; uno de 40 s, «1 min».
3. **Dado** cualquier canción suelta, **entonces** su duración sigue en m:ss.

---

### Historia 3 · Cerrar la cola y las letras deslizando (Prioridad: P2)

Con la cola o la letra abiertas, deslizo hacia abajo y la hoja se va, como Reproduciendo.

**Por qué esta prioridad**: hoy solo se cierran con el botón o con Atrás.

**Prueba independiente**: en el emulador, deslizar desde la barra superior y desde el contenido con la lista arriba y con la lista desplazada.

**Escenarios de aceptación**:

1. **Dado** la cola o las letras abiertas, **cuando** deslizo hacia abajo desde la barra superior 96 dp o más (o rápido, ≥ 400 dp/s), **entonces** la hoja se cierra y queda Reproduciendo.
2. **Dado** lo mismo con un deslizamiento corto y lento, **cuando** suelto, **entonces** la hoja vuelve a su sitio; nunca queda a medias.
3. **Dado** la lista de la cola o de la letra desplazada hacia abajo, **cuando** deslizo hacia abajo sobre el contenido, **entonces** la lista se desplaza y la hoja no se cierra; ya arriba del todo, el siguiente arrastre hacia abajo sí la mueve.
4. **Dado** la cola, **cuando** arrastro una fila por su asa para reordenar, **entonces** se reordena y la hoja no se mueve (DEC-24).
5. **Dado** cualquiera de las dos hojas, **entonces** el botón de cerrar y Atrás siguen funcionando, y la música no se detiene (INV-11).

---

### Historia 4 · Buscar con recientes y sin teclado al entrar (Prioridad: P1)

Entro a Buscar y veo la pantalla completa, sin teclado. Debajo del campo aparecen las canciones que reproduje desde Buscar; toco una y suena. Puedo quitar una con × o todas con «Borrar», y deshacerlo.

**Por qué esta prioridad**: es la mejora más visible de la tarea y la que trae diseño nuevo (123:3520 / 123:3618).

**Prueba independiente**: buscar, reproducir un resultado, volver a Buscar con el campo vacío y ver la canción en «Recientes».

**Escenarios de aceptación**:

1. **Dado** que entro a Buscar, **entonces** el teclado no se abre; sale al tocar el campo.
2. **Dado** que reproduje canciones desde los resultados, **cuando** el campo está vacío, **entonces** veo «Recientes» con hasta 8 canciones, la más reciente arriba, sin repetidas.
3. **Dado** que reproduzco otra vez una que ya estaba, **entonces** sube al primer lugar sin duplicarse.
4. **Dado** «Recientes», **cuando** toco una, **entonces** suena igual que si la tocara en los resultados (DEC-30).
5. **Dado** «Recientes», **cuando** toco su ×, **entonces** desaparece y sale un aviso con «Deshacer» que la devuelve en su lugar.
6. **Dado** «Recientes», **cuando** toco «Borrar», **entonces** se vacía, la sección desaparece y sale un aviso con «Deshacer» que las devuelve todas.
7. **Dado** que escribo en el campo, **entonces** los recientes dan paso a los resultados; al borrar el texto vuelven.
8. **Dado** que no hay recientes, **entonces** no se muestra la sección ni ningún texto de vacío.
9. **Dado** que una reciente se borra del teléfono, **entonces** deja de aparecer.

### Casos límite

- Interruptor de LRCLIB cambiado desde Ajustes mientras la letra está abierta en segundo plano: al volver, el botón refleja el valor actual.
- Lista vacía: sin total, como hoy. Canciones sin duración en sus datos suman 0 s; con canciones, el total mínimo es «1 min».
- Arrastrar la hoja y, a la mitad, tocar el botón de cerrar o Atrás: se cierra sin quedar a medias.
- Reducir movimiento activado: la hoja no se desplaza con el dedo (igual que Reproduciendo, INV-06); al soltar se cierra o se queda según el mismo umbral.
- Recientes con una canción que ya no existe: no ocupa lugar visible; las demás se ven en orden.
- «Deshacer» después de haber reproducido otra canción desde Buscar: las devueltas vuelven con su fecha original y el tope de 8 se respeta.
- Disco lleno al guardar una reciente: la reproducción no se ve afectada.

## Requisitos *(obligatorio)*

### Requisitos funcionales

- **FR-001**: Con el interruptor de LRCLIB apagado, «Cambiar letra» NO DEBE dibujarse en Letras; encendido, DEBE seguir la regla de DEC-11 de hoy. El cambio del interruptor se refleja sin cerrar la pantalla.
- **FR-002**: Con el interruptor apagado NO DEBE aparecer el aviso «Sin conexión» por «Cambiar letra».
- **FR-003**: Toda duración total de la app DEBE seguir DEC-34: se suman segundos y se redondea una vez al minuto; < 1 min → «1 min»; < 60 min → «N min»; horas exactas → «N h»; si no, «N h M min». Una sola función con pruebas.
- **FR-004**: La duración de una canción suelta NO cambia (m:ss).
- **FR-005**: Las hojas de Cola y Letras DEBEN cerrarse deslizando hacia abajo según DEC-35: desde la barra superior siempre, desde el contenido solo con la lista arriba del todo; cierran con 96 dp o 400 dp/s; siguen al dedo y nunca quedan a medias.
- **FR-006**: Reordenar la cola arrastrando el asa DEBE tener prioridad sobre cerrar la hoja.
- **FR-007**: El botón de cerrar y Atrás DEBEN seguir cerrando cada hoja; ninguna forma de cerrar detiene la música.
- **FR-008**: Buscar NO DEBE pedir el foco al entrar; el teclado sale solo al tocar el campo.
- **FR-009**: Reproducir una canción tocándola en los resultados de Buscar DEBE guardarla en recientes (solo la canción y la hora; nunca el texto buscado). Máximo 8; una repetida actualiza su hora.
- **FR-010**: Con el campo vacío y al menos una reciente existente, Buscar DEBE mostrar «Recientes» (Figma 123:3520 / 123:3618) con «Borrar» y un × por fila; sin recientes, nada.
- **FR-011**: × y «Borrar» DEBEN quitar al instante y mostrar un aviso con «Deshacer» que devuelve lo quitado (patrón DEC-32). Si falla el disco, aviso de error y nada cambia.
- **FR-012**: Tocar una reciente DEBE reproducirla como un resultado (DEC-30) y la sube al primer lugar.
- **FR-013**: Una canción que ya no está en el teléfono NO DEBE mostrarse en recientes; si la borra la propia app (DEC-08), su fila se elimina.
- **FR-014**: El × DEBE tener objetivo ≥ 48 dp y descripción con el nombre de la canción (INV-06).

### Entidades clave

- **Reciente de Buscar** (TBL-SEARCH-RECENTS): `media_id` (único) y `played_at`. Máximo 8 filas. Tabla nueva de la base local; la versión sube a 4 con migración automática (solo agrega la tabla).

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: Con el interruptor apagado, en 0 de 10 aperturas de Letras aparece «Cambiar letra» ni el aviso «Sin conexión».
- **SC-002**: Ningún total de la app muestra más de 59 minutos sin convertirlos a horas.
- **SC-003**: Cerrar Cola o Letras deslizando funciona en 10 de 10 intentos con el gesto sobre el umbral, y 0 de 10 reordenamientos de la cola la cierran.
- **SC-004**: Al entrar a Buscar, 0 de 10 veces se abre el teclado.
- **SC-005**: Una canción reproducida desde Buscar aparece en «Recientes» en el primer lugar al volver al campo vacío, en 10 de 10 intentos.
- **SC-006**: Actualizar la app conserva favoritas, listas, historial, cola y letras (la base pasa de la versión 3 a la 4 sin pérdida).

## Supuestos

- «Opciones de letra» de la entrada es el renglón de chips de Letras (SCR-60), donde vive hoy «Cambiar letra»; la hoja SCR-61 (Figma 38:1690) no tiene esa opción. DEC-11 cita SCR-61; se anota en el reporte.
- Totales hoy: Álbum (SCR-24), Lista y Favoritas (SCR-32). Detalle de artista, Inicio y Biblioteca no muestran totales y no se agregan.
- Cola y Letras hoy no son hojas modales: son capas a pantalla completa dentro de Reproduciendo que entran desde abajo, sin gesto de cierre.
- No se animan cosas nuevas (la tarea 13 es de movimiento): el seguimiento del dedo es parte del gesto, y al soltar se reutiliza el movimiento que ya existe.
- Las recientes se registran solo al tocar una canción en los resultados o en «Recientes»; no desde el menú ⋮ (Reproducir siguiente, Agregar a la cola).
