package com.luis.rola.core.designsystem

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

/** Teléfono acostado (DEC-38). Tabletas y plegables quedan fuera: basta la orientación. */
@Composable
@ReadOnlyComposable
fun enHorizontal() = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

/**
 * Si una entrada animada ya se mostró antes de girar (DEC-38). Guarda la actividad en que se mostró: tras el giro
 * la actividad es otra y [alGirar] es `true`; al salir y volver con la misma, la entrada se repite como siempre.
 */
class EntradaMostrada(private val guardada: MutableIntState, private val actividad: Int) {
    var alGirar = guardada.intValue != 0 && guardada.intValue != actividad
        private set

    fun marcar() {
        guardada.intValue = actividad
        alGirar = false
    }

    /** Dejó de verse sin desmontarse (otra vista del pager, sin resultados): la próxima vez se anima. */
    fun olvidar() {
        guardada.intValue = 0
        alGirar = false
    }
}

@Composable
fun rememberEntradaMostrada(): EntradaMostrada {
    val actividad = System.identityHashCode(LocalContext.current)
    val guardada = rememberSaveable { mutableIntStateOf(0) }
    return remember { EntradaMostrada(guardada, actividad) }
}
