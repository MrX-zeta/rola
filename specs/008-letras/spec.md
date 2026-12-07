# Especificación: Letras

**Carpeta**: `specs/008-letras`

**Creada**: 2026-12-02

**Estado**: Borrador

**Tarea**: `ai/handoff/siguiente.md` · Tarea 09 · Grafo 1.13.0

**Entrada**: «Al tocar la carátula de Reproduciendo (o «Letra») veo la letra de la canción. Si tiene tiempos, la línea actual se resalta y la lista avanza sola; si no, la leo como texto. Si no hay letra, me ofrece buscarla en el teléfono (carpeta con archivos .lrc) o en internet (LRCLIB), si lo activé. Puedo cambiar de versión cuando la duración no coincide y ajustar el desfase de 0.5 en 0.5 s. En Ajustes activo o apago la búsqueda en internet, elijo la carpeta de letras y veo y borro las letras guardadas.»

**Referencias del grafo**: pantallas SCR-60 (Letras), SCR-61 (Opciones de letra), SCR-62 (Cambiar letra), SCR-63 (Sin letra), SCR-71 (Letras descargadas), SCR-75 (Ajustes con LRCLIB resaltado) y Reproduciendo (36:1465 / 51:4482), cada una con `figma_nodo` y `figma_nodo_claro`; decisiones DEC-10 (fuentes), DEC-11 (coincidencia y desfase), DEC-12 (LRCLIB apagado), DEC-13 (Ajustes), DEC-15 (color de la portada), DEC-24 (tocar la carátula), DEC-23 (legal), DEC-09 (retroalimentación), DEC-27 (relieve solo en SCR-63), DEC-28 (movimiento), DEC-08 (borrar canción borra su letra); tecnología TEC-LRCLIB; tabla TBL-LYRICS; almacén KV-DATASTORE; operaciones OP-10 a OP-13; pendientes PEND-04 (no entra) y PEND-08 (resuelto, opción A); invariantes INV-01, INV-04, INV-05, INV-06, INV-09, INV-10, INV-11. Ante cualquier duda manda el nodo del grafo y, en lo visual, Figma.

## Aclaraciones

### Sesión 2026-12-02

Respondidas por la tarea 09 (Paso B2), salvo las tres últimas, que respondió Brian.

- P: ¿En qué orden se buscan las letras y qué se guarda? → R: guardada en la app, `.lrc` de la carpeta, LRCLIB si está encendido; lo de la carpeta y LRCLIB se guarda en la app (FR-002, FR-005).
- P: ¿Qué se ve al abrir? → R: guardada o carpeta sin red → SCR-60; si no, SCR-61; si ya se intentó y no hubo, SCR-63 (FR-002 a FR-004).
- P: ¿Qué pasa con LRCLIB apagado? → R: «Buscar en internet» lleva a Ajustes con SCR-75 (borde de acento que pulsa, fijo con reducir movimiento); al volver encendido se busca una vez; por defecto apagado (FR-040, FR-047, FR-048).
- P: ¿Qué se reconoce de un `.lrc`? → R: `[mm:ss.xx]` (varias por línea), metadatos ignorados, `[offset:±ms]` respetado; sin etiquetas, texto plano (FR-020 a FR-022).
- P: ¿Cómo se mueve la línea activa? → R: por posición + desfase, color del tema, desplazamiento ≤ 300 ms (sin animar con reducir movimiento); a mano se pausa 4 s; tocar una línea no salta (FR-010 a FR-012).
- P: ¿Cómo es el desfase? → R: ±0.5 s, tope ±10 s, por canción, «DESFASE +0.5 s» (FR-053).
- P: ¿Cómo se habla con LRCLIB? → R: HTTPS, identificador «Rola/<versión>» sin datos personales, ~10 s de espera; exacta con duración y luego general; limpieza DEC-11; sin conexión, aviso con «Reintentar»; sin resultado, SCR-63 (FR-041 a FR-045).
- P: ¿Cuándo aparece «Cambiar letra» y qué muestra? → R: si la duración difiere más de 2 s; lista con tipo, duración y diferencia; «Usar esta letra» (FR-050, FR-051).
- P: ¿Cómo se elige la carpeta? → R: selector del sistema con ruta sugerida (SnapTube Audio, Music, Download), permiso persistente; Ajustes muestra su nombre (FR-030 a FR-032).
- P: ¿Cómo es Letras descargadas? → R: A–Z por título, «N letras · X KB»; quitar una con «Deshacer»; «Borrar todas» con diálogo y aviso; borrar la canción borra su letra (FR-061 a FR-064).
- P: ¿Inicio tiene mosaico de Letras? → R: no (FR-070).
- P: ¿De qué color es Letras? → R: de la carátula (PEND-08 A) con contraste asegurado; relieve solo en SCR-63 (FR-015, FR-071).
- P: ¿Qué se hace con el ⋮ que Figma dibuja en Reproduciendo y Letras? → R: no se muestra; queda el hueco de 48 dp para centrar el título hasta que el grafo defina su menú (FR-016).
- P: ¿El ícono central de la fila inferior de Reproduciendo (Figma) abre Letras? → R: no se pone; la fila queda con temporizador y cola (FR-001).
- P: ¿Cómo se quita una letra en Letras descargadas? → R: solo con el bote de cada fila (como Figma), con aviso y «Deshacer»; sin deslizar (FR-062).

## Escenarios de usuario y pruebas *(obligatorio)*

### Historia 1 · Ver la letra guardada o del teléfono (Prioridad: P1)

Mientras suena una canción quiero tocar la carátula y leer su letra; si tiene tiempos, que la línea que se canta se resalte y la lista me siga.

**Por qué esta prioridad**: es el núcleo de la función y funciona sin red ni permisos nuevos una vez que hay una letra.

**Prueba independiente**: con una carpeta de letras elegida que tenga `Cancion.lrc` junto a `Cancion.mp3`, reproducir la canción, tocar la carátula y ver la letra avanzar; cerrar, quitar el permiso de la carpeta, volver a abrir y verla igual (ya guardada en la app).

**Escenarios de aceptación**:

1. **Dado** Reproduciendo, **cuando** toco la carátula o el botón «Letra», **entonces** se abre Letras de la canción actual.
2. **Dado** una letra con tiempos, **cuando** la canción avanza, **entonces** la línea actual se resalta y la lista se desplaza para mantenerla a la vista.
3. **Dado** una letra sin tiempos, **entonces** la veo como texto que se desplaza a mano, sin resaltado ni desfase.
4. **Dado** que la letra no estaba guardada pero hay un `.lrc` con el mismo nombre del audio en la carpeta elegida, **cuando** abro Letras, **entonces** se muestra y queda guardada en la app.
5. **Dado** que desplazo la letra a mano, **entonces** el seguimiento se pausa y vuelve solo a los 4 s sin tocar.
6. **Dado** Letras abierta, **cuando** toco una línea, **entonces** no pasa nada con la reproducción (no salta).
7. **Dado** Letras abierta, **cuando** cambia la canción, **entonces** Letras muestra la letra de la nueva canción (o su estado sin letra).
8. **Dado** Letras abierta, **entonces** puedo pausar o reanudar y ver el avance sin salir.

---

### Historia 2 · Buscar una letra que no tengo (Prioridad: P1)

Si la canción no tiene letra quiero que la app me diga dónde buscarla: en una carpeta de mi teléfono o en internet.

**Por qué esta prioridad**: sin este camino, la primera vez nunca habrá letra.

**Prueba independiente**: con una canción sin letra, tocar la carátula, ver las dos opciones, elegir «En el teléfono», escoger una carpeta con su `.lrc` y ver la letra.

**Escenarios de aceptación**:

1. **Dado** una canción sin letra guardada ni `.lrc` en la carpeta (o sin carpeta elegida) y sin intento previo, **cuando** toco la carátula, **entonces** se abre la hoja «Buscar letra» con «En el teléfono» y «En internet».
2. **Dado** la hoja, **cuando** toco «En el teléfono», **entonces** se abre el selector de carpetas del sistema, sugiriendo una ruta común; al elegir una, la app la recuerda y busca el `.lrc` ahí.
3. **Dado** que se buscó y no hubo resultado, **entonces** veo «No encontramos la letra» con «Elegir carpeta» y «Buscar en internet».
4. **Dado** la hoja o «Sin letra», con LRCLIB **encendido**, **cuando** toco «En internet» / «Buscar en internet», **entonces** se busca en LRCLIB con indicador de progreso y, si hay resultado, se muestra Letras y la letra queda guardada.
5. **Dado** que estoy sin conexión, **cuando** busco en internet, **entonces** un aviso dice que no hay conexión con «Reintentar»; la música sigue sonando.
6. **Dado** que una letra se descargó, **cuando** vuelvo a abrirla sin red, **entonces** se muestra igual.

---

### Historia 3 · Activar la búsqueda en internet (Prioridad: P1)

Si toco «En internet» con la búsqueda apagada, quiero que me lleven a donde se enciende y que, al volver, la búsqueda ocurra sola.

**Por qué esta prioridad**: LRCLIB viene apagado; sin este camino nadie descubre cómo encenderlo.

**Prueba independiente**: con LRCLIB apagado, tocar «En internet», ver Ajustes con la fila resaltada, encenderla, volver y ver la letra buscada.

**Escenarios de aceptación**:

1. **Dado** que nunca toqué el interruptor, **entonces** «Buscar letras en internet» está apagado y la opción «En internet» de la hoja muestra la etiqueta «Apagado».
2. **Dado** LRCLIB apagado, **cuando** toco «En internet» o «Buscar en internet», **entonces** se abre Ajustes con la fila del interruptor resaltada con borde de acento que pulsa (fijo si se pide reducir movimiento).
3. **Dado** ese Ajustes, **cuando** enciendo el interruptor y vuelvo, **entonces** la búsqueda en internet se lanza una sola vez.
4. **Dado** ese Ajustes, **cuando** vuelvo sin encenderlo, **entonces** no se busca nada y no sale ninguna conexión.

---

### Historia 4 · Elegir la versión y ajustar el desfase (Prioridad: P2)

Si la letra descargada no coincide con mi archivo quiero elegir otra versión, y si va adelantada o atrasada, corregirla en pasos de medio segundo.

**Por qué esta prioridad**: mejora la letra que ya se ve; no bloquea leerla.

**Prueba independiente**: con una letra de LRCLIB cuya duración difiere más de 2 s, tocar «Cambiar letra», elegir otra versión y verla; pulsar +0.5 dos veces y ver «DESFASE +1.0 s» y la línea resaltada adelantarse; cerrar y volver: el desfase se conserva.

**Escenarios de aceptación**:

1. **Dado** una letra de LRCLIB con duración que difiere más de 2 s de la canción, **entonces** Letras muestra «Cambiar letra».
2. **Dado** «Cambiar letra», **cuando** lo toco, **entonces** se abre una hoja con la duración de la canción y las versiones encontradas, cada una con su tipo (Sincronizada / Solo texto), duración y diferencia («Igual», «+5 s», «−3 s», o «–» si no tiene duración), con la actual marcada.
3. **Dado** la hoja, **cuando** elijo otra y toco «Usar esta letra», **entonces** se guarda en lugar de la anterior y Letras la muestra.
4. **Dado** una letra con tiempos, **cuando** toco +0.5 o −0.5, **entonces** el desfase cambia en 0.5 s, se muestra como «DESFASE +0.5 s» y el resaltado se mueve en consecuencia.
5. **Dado** un desfase de +10 s, **cuando** toco +0.5, **entonces** no cambia (tope ±10 s) y el botón lo indica.
6. **Dado** un desfase ajustado, **cuando** cierro y vuelvo a abrir la app, **entonces** se conserva para esa canción.

---

### Historia 5 · Gestionar las letras guardadas (Prioridad: P2)

En Ajustes quiero ver qué letras tengo guardadas, cuánto ocupan, borrar algunas o todas, y cambiar la carpeta de letras.

**Por qué esta prioridad**: es mantenimiento; la función sirve sin esto.

**Prueba independiente**: con varias letras guardadas, abrir Ajustes → «Letras descargadas», ver la lista A–Z con el total, quitar una y deshacer, luego «Borrar todas» y confirmar.

**Escenarios de aceptación**:

1. **Dado** Ajustes, **entonces** veo «Carpeta de letras» con el nombre de la carpeta elegida (o que no hay), y la sección LETRAS con «Buscar letras en internet» y «Letras descargadas · N letras · X KB».
2. **Dado** «Carpeta de letras», **cuando** la toco, **entonces** se abre el selector del sistema y, al elegir, la fila muestra el nombre nuevo.
3. **Dado** «Letras descargadas», **entonces** veo todas las letras guardadas ordenadas por título A–Z, con artista, tipo y tamaño, y arriba «N letras · X KB en tu teléfono».
4. **Dado** la lista, **cuando** toco el bote de una fila, **entonces** desaparece y un aviso ofrece «Deshacer», que la devuelve igual.
5. **Dado** la lista, **cuando** toco «Borrar todas», **entonces** un diálogo pide confirmar; al confirmar se borran y un aviso lo dice.
6. **Dado** que no hay letras guardadas, **entonces** la pantalla muestra un estado vacío que lo explica.
7. **Dado** que borro una canción del dispositivo, **entonces** su letra guardada también se borra.

---

### Casos límite

- `.lrc` con varias etiquetas de tiempo en una línea: la línea aparece en cada tiempo.
- `.lrc` con etiquetas de metadatos (`[ar:]`, `[ti:]`, `[al:]`, `[by:]`, `[length:]`…): se ignoran; `[offset:±ms]` se respeta.
- `.lrc` sin ninguna etiqueta de tiempo: se muestra como texto plano.
- Líneas vacías en una letra con tiempos: se conservan como pausa, sin resaltar texto vacío.
- Líneas con tiempos desordenados en el archivo: se muestran por tiempo.
- Archivo `.lrc` enorme, binario o ilegible: se descarta como si no existiera, sin cerrar la app.
- Respuesta de LRCLIB vacía, mal formada, demasiado grande o con tiempos inválidos: se trata como «sin resultado» (INV-10).
- LRCLIB tarda más de ~10 s: se cancela y se avisa como error de conexión con «Reintentar».
- Título con «(Official Video)», «[Lyrics]», «Artista - » al inicio, etc.: se limpia antes de buscar (DEC-11).
- Canción sin artista o con «<unknown>»: se busca solo por título.
- Letra instrumental de LRCLIB: se muestra un mensaje de canción instrumental en lugar de líneas.
- La carpeta elegida ya no existe o se revocó su permiso: se trata como si no hubiera carpeta y Ajustes lo refleja.
- Se cambia de canción mientras se busca en internet: el resultado se guarda para la canción que lo pidió y no se muestra en la otra.
- Toques repetidos en «Buscar en internet»: solo corre una búsqueda.
- «Reducir movimiento»: el cambio de línea y la entrada a Letras son instantáneos o un fundido corto; el resaltado de SCR-75 es un borde fijo.
- Letra del sistema grande: las líneas largas se parten en varias filas; nada se corta.
- Desfase en una letra sin tiempos: no se muestra.
- Letra guardada de una canción que ya no existe: se borra junto con la canción (DEC-08).

## Requisitos *(obligatorio)*

### Requisitos funcionales

**Abrir Letras (DEC-24, DEC-10, OP-10)**

- **FR-001**: Tocar la carátula de Reproduciendo o el botón «Letra» DEBE abrir lo mismo: Letras de la canción actual. La fila inferior de Reproduciendo no suma ícono de letras (queda temporizador y cola).
- **FR-002**: Al abrir, la app DEBE buscar sin red, en orden: (1) letra guardada en la app, (2) `.lrc` con el mismo nombre del audio en la carpeta elegida. Si encuentra una, muestra Letras (SCR-60).
- **FR-003**: Si no encuentra y no se ha intentado buscar para esa canción, DEBE mostrar la hoja «Buscar letra» (SCR-61) sobre Reproduciendo, con «En el teléfono» y «En internet»; esta última muestra «Apagado» si LRCLIB lo está.
- **FR-004**: Si ya se intentó y no hubo resultado, DEBE mostrar «Sin letra» (SCR-63) con «Elegir carpeta» y «Buscar en internet».
- **FR-005**: Lo encontrado en la carpeta o en LRCLIB DEBE guardarse en la app para mostrarse después sin permiso de carpeta ni red.
- **FR-006**: Letras DEBE seguir a la canción que suena: si cambia, se vuelve a resolver la letra de la nueva.

**Mostrar la letra (SCR-60)**

- **FR-010**: Una letra con tiempos DEBE resaltar la línea activa —la última cuyo tiempo, más el desfase, ya pasó— con el color del tema y mantenerla a la vista con un desplazamiento suave (≤ 300 ms).
- **FR-011**: Si el usuario desplaza a mano, el seguimiento DEBE pausarse y volver tras 4 s sin tocar.
- **FR-012**: Tocar una línea NO DEBE cambiar la posición de la canción.
- **FR-013**: Una letra sin tiempos DEBE mostrarse como texto plano desplazable, sin resaltado ni desfase.
- **FR-014**: Letras DEBE mostrar título y artista, la fuente («Teléfono» o «LRCLIB») y el tipo («Sincronizada» o «Solo texto»), la barra de avance con tiempos y reproducir/pausa.
- **FR-015**: Letras DEBE tomar el color de la carátula, como Reproduciendo, con contraste de texto asegurado (DEC-15, PEND-08 A).
- **FR-016**: Reproduciendo y Letras NO DEBEN mostrar el botón ⋮ de Figma; su lugar queda vacío para centrar el título.

**Archivo `.lrc` (DEC-10)**

- **FR-020**: Se DEBEN reconocer etiquetas `[mm:ss]`, `[mm:ss.x]`, `[mm:ss.xx]` y `[mm:ss.xxx]`, varias por línea.
- **FR-021**: Se DEBEN ignorar las etiquetas de metadatos y respetar `[offset:±ms]`.
- **FR-022**: Un archivo sin etiquetas de tiempo DEBE tratarse como texto plano.
- **FR-023**: El archivo se busca con el mismo nombre base que el audio (sin importar mayúsculas de la extensión) en la carpeta elegida.

**Carpeta de letras (DEC-10, KV-DATASTORE)**

- **FR-030**: La carpeta se elige con el selector del sistema, sugiriendo una ruta común (SnapTube Audio, Music o Download), y el permiso DEBE recordarse entre reinicios.
- **FR-031**: Se DEBE poder elegir desde la hoja «Buscar letra» («En el teléfono»), desde «Sin letra» («Elegir carpeta») y desde Ajustes («Carpeta de letras»).
- **FR-032**: Ajustes DEBE mostrar el nombre de la carpeta elegida o que no hay ninguna.
- **FR-033**: Al elegir carpeta desde Letras, la app DEBE buscar enseguida el `.lrc` de la canción actual.

**LRCLIB (DEC-11, DEC-12, TEC-LRCLIB, INV-01, INV-10)**

- **FR-040**: La búsqueda en internet DEBE estar apagada por defecto y solo ocurrir con el interruptor encendido y por una acción del usuario.
- **FR-041**: Lo único que sale del teléfono DEBE ser título, artista, álbum y duración de la canción, con un identificador de la app sin datos personales.
- **FR-042**: Antes de buscar, el título DEBE limpiarse según DEC-11.
- **FR-043**: Se DEBE intentar primero la búsqueda exacta con duración y, si no da resultado, la búsqueda general.
- **FR-044**: Toda respuesta DEBE validarse (tamaño, formato, tiempos); una inválida cuenta como «sin resultado».
- **FR-045**: Sin conexión o con tiempo de espera agotado (~10 s), DEBE mostrarse un aviso con «Reintentar»; sin resultado, «Sin letra» (SCR-63).
- **FR-046**: La búsqueda NUNCA DEBE pausar, cortar ni retrasar la reproducción (INV-10, INV-11).
- **FR-047**: Con LRCLIB apagado, «En internet» / «Buscar en internet» DEBE abrir Ajustes con la fila del interruptor resaltada (SCR-75): borde de acento que pulsa, fijo con «reducir movimiento».
- **FR-048**: Al volver de ese Ajustes con LRCLIB ya encendido, la búsqueda DEBE lanzarse una sola vez; si sigue apagado, no se busca.

**Cambiar letra y desfase (DEC-11, OP-13)**

- **FR-050**: «Cambiar letra» DEBE aparecer cuando la letra viene de LRCLIB y su duración difiere más de 2 s de la canción.
- **FR-051**: La hoja «Cambiar letra» (SCR-62) DEBE listar los resultados de la búsqueda general con tipo, duración y diferencia («Igual» si está dentro de 2 s, «+N s» / «−N s», «–» sin duración), ordenados del más parecido al menos, con la actual marcada, y «Usar esta letra».
- **FR-052**: Elegir otra versión DEBE reemplazar la letra guardada de esa canción.
- **FR-053**: El desfase DEBE ajustarse en pasos de 0.5 s con «−0.5» y «+0.5», con tope ±10 s, mostrarse como «DESFASE +0.5 s» y guardarse por canción.
- **FR-054**: El desfase solo DEBE ofrecerse en letras con tiempos.

**Ajustes y Letras descargadas (DEC-13, SCR-71, SCR-75, DEC-08)**

- **FR-060**: Ajustes DEBE sumar «Carpeta de letras» y la sección LETRAS con «Buscar letras en internet» (interruptor) y «Letras descargadas» (N letras · X KB), en el lugar y orden de Figma (40:1829).
- **FR-061**: «Letras descargadas» DEBE listar todas las letras guardadas, A–Z por título, con artista, tipo y tamaño, y arriba el total («N letras · X KB en tu teléfono») con «Borrar todas».
- **FR-062**: Cada fila DEBE tener un botón de borrar (bote, con descripción accesible); quitar una letra DEBE poder deshacerse desde el aviso. No se quita deslizando.
- **FR-063**: «Borrar todas» DEBE pedir confirmación con un diálogo y avisar el resultado.
- **FR-064**: Borrar una canción del dispositivo DEBE borrar su letra guardada.
- **FR-065**: Sin letras guardadas, la pantalla DEBE mostrar un estado vacío.

**Transversales**

- **FR-070**: Inicio NO DEBE tener mosaico de Letras.
- **FR-071**: Solo «Sin letra» (SCR-63) lleva relieve; lo demás es plano (DEC-27).
- **FR-072**: Movimiento ≤ 300 ms: entrada a Letras con la transición habitual, cambio de línea suave y hojas con la animación de siempre; con «reducir movimiento», instantáneo o fundido corto (DEC-28).
- **FR-073**: Colores, tipografía, formas y espacios salen del tema (INV-04); textos en español.
- **FR-074**: Botones ≥ 48 dp, botones de ícono con descripción, contraste ≥ 4.5:1 en ambos temas, tamaño de letra del sistema; la línea activa se anuncia al lector de pantalla sin interrumpir a cada cambio (INV-06).
- **FR-075**: Toda operación muestra su resultado: progreso al buscar, aviso al guardar, borrar o fallar (INV-05, DEC-09).
- **FR-076**: Los Términos ya cubren letras y LRCLIB (DEC-23); el aviso de privacidad DEBE seguir siendo verdadero con lo que envía LRCLIB.
- **FR-077**: No se leen letras incrustadas en el audio (PEND-04 no entra).

### Entidades clave

- **Letra guardada**: una por canción. Canción, fuente (teléfono o LRCLIB), si tiene tiempos, contenido, desfase, identificador de LRCLIB, duración de la letra, fecha de guardado. TBL-LYRICS.
- **Línea de letra**: tiempo (si tiene) y texto. Se obtiene al leer el contenido; no se guarda aparte.
- **Resultado de LRCLIB**: identificador, título, artista, álbum, duración, si tiene tiempos, si es instrumental, contenido. Temporal; solo se guarda el elegido.
- **Ajustes de letras**: búsqueda en internet encendida o apagada (`lrclib_enabled`) y carpeta elegida (`lyrics_folder_uri`). KV-DATASTORE.

## Criterios de éxito *(obligatorio)*

### Resultados medibles

- **SC-001**: Con una letra guardada o en la carpeta, verla toma 1 toque desde Reproduciendo y aparece en menos de 1 s, sin red.
- **SC-002**: La línea resaltada coincide con lo que suena con un margen de ±0.3 s (más el desfase elegido).
- **SC-003**: Desde una canción sin letra con LRCLIB apagado, llegar a ver la letra de internet toma como máximo 4 toques (carátula, En internet, interruptor, volver).
- **SC-004**: En el 100 % de las pruebas sin conexión, la música sigue sin cortes y aparece el aviso con «Reintentar».
- **SC-005**: Con LRCLIB apagado, la app no hace ninguna conexión de red en ningún flujo.
- **SC-006**: Una letra descargada se vuelve a ver sin red en el 100 % de los casos.
- **SC-007**: SCR-60 a 63, SCR-71 y las filas nuevas de Ajustes coinciden con Figma en contenido y tokens, en oscuro y en claro.

## Supuestos

- La búsqueda en internet usa LRCLIB tal como lo describe TEC-LRCLIB; no se agrega otro servicio ni librería de red.
- La primera vez que hace falta red, la app declara el permiso de internet; no hay otra conexión.
- La fuente «tags» de TBL-LYRICS (letras incrustadas, PEND-04) no se usa en esta función.
- La hoja «Buscar letra» y «Cambiar letra» reutilizan el estilo de las hojas existentes.
- Las rutas sugeridas al elegir carpeta son solo el punto de partida del selector; el usuario puede elegir cualquier carpeta.
