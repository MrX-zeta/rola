# Investigación: Reanudar con la app cerrada

## 1. Cómo llega el «play» con la app cerrada
- **Decisión**: declarar `androidx.media3.session.MediaButtonReceiver` en el manifiesto. Con el proceso muerto, el sistema entrega la tecla de los audífonos (o el play de la tarjeta de medios) a ese receptor, que arranca `PlaybackService` y pasa la orden a la sesión.
- **Por qué**: sin el receptor, Android no tiene a quién darle la tecla y no pasa nada (lo que describe PEND-11).
- **Widget**: ya funciona por otra ruta (se conecta a la sesión y espera `EXTRA_LISTO`, tarea 10); no cambia.

## 2. Qué devuelve `onPlaybackResumption`
- Media3 1.11.1 (`MediaSessionImpl.handleMediaControllerPlayRequestInternal`) solo lo llama si el reproductor no tiene canción actual. Si el futuro **falla**, Media3 da play al reproductor tal como esté; si **tiene éxito**, llama a `setMediaItems`, que baraja de nuevo y perdería el orden aleatorio guardado.
- **Decisión**: la restauración de `onCreate` (DEC-31) pasa a ser un `Deferred` compartido. `onPlaybackResumption` espera ese mismo trabajo y devuelve un futuro fallido a propósito: Media3 entonces da play a la cola ya restaurada, con su orden aleatorio, repetir y origen intactos. Sin nada guardado el reproductor sigue vacío y el play no hace nada.
- **Por qué**: una sola lectura de lo guardado para abrir la app, el widget y los audífonos (FR-005); no hay forma de pasar el orden aleatorio por `MediaItemsWithStartPosition`.
- **Costo**: Media3 escribe un `Log.e` al recibir el fallo. Es solo un registro; se anota en el código.
- **Alternativas**: devolver la cola con éxito (pierde el orden aleatorio, FR-001); restaurar dos veces (duplica lógica y abre carreras).

## 3. Abrir la app no suena
- Sin cambios: abrir la app solo conecta un controlador, que no manda play. La restauración sigue en pausa (DEC-31).

## 4. Errores
- Si leer lo guardado falla, `restaurar()` ya devuelve sin cola; el `Deferred` termina y el play no hace nada (FR-007).
