package com.luis.rola.feature.widget

import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.luis.rola.core.media.PlaybackService
import com.luis.rola.feature.onboarding.hasMusicPermission
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Botones del widget: la orden va a la sesión de PlaybackService, como la de la app (FR-020, FR-021).
 * Conectarse arranca el servicio si no estaba, y este restaura la cola guardada en pausa (DEC-31).
 */
class WidgetControl : ActionCallback {

    override suspend fun onAction(receiverContext: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val context = receiverContext.applicationContext // el de un receptor no puede conectarse a servicios
        val orden = parameters[ORDEN] ?: return
        if (!context.hasMusicPermission()) return // FR-013: la tarjeta ya abre Rola
        withContext(Dispatchers.Main) { // MediaController vive en el hilo principal
            val listo = CompletableDeferred<Unit>()
            val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
            val future = MediaController.Builder(context, token)
                .setListener(object : MediaController.Listener {
                    override fun onExtrasChanged(controller: MediaController, extras: Bundle) {
                        if (extras.getBoolean(PlaybackService.EXTRA_LISTO)) listo.complete(Unit)
                    }
                })
                .buildAsync()
            val c = suspendCancellableCoroutine<MediaController?> { cont ->
                future.addListener({ cont.resume(runCatching { future.get() }.getOrNull()) }, ContextCompat.getMainExecutor(context))
            } ?: return@withContext
            try {
                // Hasta restaurar, una orden se perdería contra una cola vacía (como PlayerConnection).
                if (!c.sessionExtras.getBoolean(PlaybackService.EXTRA_LISTO) && withTimeoutOrNull(5_000) { listo.await() } == null) {
                    return@withContext
                }
                when (orden) {
                    PREVIOUS -> c.seekToPrevious()
                    NEXT -> c.seekToNext()
                    TOGGLE -> if (c.isPlaying) {
                        c.pause()
                    } else {
                        if (c.playbackState == Player.STATE_IDLE) c.prepare()
                        c.play()
                        // Que alcance a sonar (y el servicio a pasar a primer plano) antes de soltarlo.
                        withTimeoutOrNull(3_000) { while (!c.isPlaying) delay(50) }
                    }
                }
            } finally {
                c.release()
            }
        }
    }

    companion object {
        val ORDEN = ActionParameters.Key<String>("orden")
        const val PREVIOUS = "anterior"
        const val TOGGLE = "reproducir"
        const val NEXT = "siguiente"
    }
}
