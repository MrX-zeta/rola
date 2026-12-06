package com.luis.rola.feature.widget

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.action.Action
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.RowScope
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.semantics.contentDescription
import androidx.glance.semantics.semantics
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.request.transformations
import coil3.toBitmap
import coil3.transform.RoundedCornersTransformation
import com.luis.rola.MainActivity
import com.luis.rola.R
import com.luis.rola.RolaApp
import com.luis.rola.core.data.Song
import com.luis.rola.core.data.ThemeMode
import com.luis.rola.core.designsystem.RolaColors
import com.luis.rola.core.designsystem.RolaDarkColors
import com.luis.rola.core.designsystem.RolaLightColors
import com.luis.rola.feature.onboarding.hasMusicPermission
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import androidx.glance.color.ColorProvider as DiaNoche

/** El sistema lo crea y lo actualiza (res/xml/rola_widget_info.xml). */
class RolaWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = RolaWidget()
}

private val PORTADA = 104.dp

/** Widget SCR-80 (Figma 41:1906 / claro 51:5652). Plano, sin animaciones (FR-060). RolaApp lo redibuja al cambiar algo. */
class RolaWidget : GlanceAppWidget() {

    private class Datos(val estado: WidgetState, val portada: Bitmap?, val colores: Colores)

    // Glance reutiliza la sesión abierta sin volver a llamar a provideGlance: los cambios llegan como flujo.
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val container = (context.applicationContext as RolaApp).container
        val datos = combine(container.nowPlaying, container.preferences.theme) { now, tema ->
            val permiso = context.hasMusicPermission()
            val songs = if (permiso) container.songs.first() else emptyList()
            // La que sonaría al restaurar: si la guardada ya no existe, la siguiente (DEC-31).
            val guardada = container.playback.load()?.keepExisting(songs.map { it.id }.toSet())?.let { it.ids[it.progress.index] }
            val estado = widgetState(now, guardada, songs, permiso)
            Datos(estado, (estado as? WidgetState.Playing)?.let { portada(context, it.song) }, Colores(tema))
        }
        val inicial = datos.first()
        provideContent {
            val d by datos.collectAsState(inicial)
            Tarjeta(d.estado, d.portada, d.colores)
        }
    }

    /** Al tamaño en que se dibuja (FR-031); esquinas en el bitmap porque cornerRadius no recorta en Android 11. */
    private suspend fun portada(context: Context, song: Song): Bitmap? {
        val d = context.resources.displayMetrics.density
        val px = (PORTADA.value * d).toInt()
        val request = ImageRequest.Builder(context)
            .data(song)
            .size(px)
            .transformations(RoundedCornersTransformation(20 * d))
            .allowHardware(false) // RemoteViews no admite bitmaps de hardware
            .build()
        return SingletonImageLoader.get(context).execute(request).image?.toBitmap()
    }
}

/** Colores del tema elegido en Ajustes; «Sistema» sigue el modo del teléfono (FR-003). Nada de la carátula (PEND-08 A). */
private class Colores(private val tema: ThemeMode) {
    private fun rol(f: (ColorScheme) -> Color): ColorProvider = when (tema) {
        ThemeMode.DARK -> ColorProvider(f(RolaDarkColors))
        ThemeMode.LIGHT -> ColorProvider(f(RolaLightColors))
        ThemeMode.SYSTEM -> DiaNoche(day = f(RolaLightColors), night = f(RolaDarkColors))
    }

    val tarjeta = rol { it.surfaceContainer }
    val hueco = rol { it.surface }
    val texto = rol { it.onSurface }
    val textoSuave = rol { it.onSurfaceVariant }
    val acento = ColorProvider(RolaColors().accent)
    val sobreAcento = ColorProvider(RolaColors().onAccent)
}

private val abrirApp: Action get() = actionStartActivity<MainActivity>()

@Composable
private fun Tarjeta(estado: WidgetState, portada: Bitmap?, c: Colores) {
    val vacio = estado !is WidgetState.Playing
    Box(
        GlanceModifier.fillMaxSize().background(c.tarjeta).cornerRadius(28.dp)
            .then(if (vacio) GlanceModifier.clickable(abrirApp) else GlanceModifier),
    ) {
        Row(GlanceModifier.fillMaxSize().padding(start = 14.dp, end = 16.dp, top = 14.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            when (estado) {
                is WidgetState.Playing -> Cancion(estado, portada, c)
                WidgetState.Empty -> Vacio(c)
            }
        }
        Box(GlanceModifier.fillMaxSize().padding(top = 14.dp, end = 16.dp), contentAlignment = Alignment.TopEnd) {
            Image(ImageProvider(R.drawable.ic_rola_marca), null, GlanceModifier.size(18.dp), colorFilter = ColorFilter.tint(c.acento))
        }
    }
}

@Composable
private fun RowScope.Cancion(estado: WidgetState.Playing, portada: Bitmap?, c: Colores) {
    val ctx = LocalContext.current
    val song = estado.song
    val artista = song.artist ?: ctx.getString(R.string.artista_desconocido)
    if (portada != null) {
        Image(ImageProvider(portada), null, GlanceModifier.size(PORTADA).clickable(abrirApp))
    } else {
        Hueco(R.drawable.ic_music_note, c.textoSuave, c, GlanceModifier.clickable(abrirApp))
    }
    Spacer(GlanceModifier.width(16.dp))
    Column(GlanceModifier.defaultWeight()) {
        Column(
            GlanceModifier.clickable(abrirApp).semantics { contentDescription = ctx.getString(R.string.widget_cancion, song.title, artista) },
        ) {
            Text(song.title, style = TextStyle(c.texto, 16.sp, FontWeight.Medium), maxLines = 1)
            Spacer(GlanceModifier.height(2.dp))
            Text(artista, style = TextStyle(c.textoSuave, 13.sp), maxLines = 1)
        }
        Spacer(GlanceModifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Boton(R.drawable.ic_skip_previous, R.string.anterior, WidgetControl.PREVIOUS, c.texto)
            Spacer(GlanceModifier.width(4.dp))
            Box(
                GlanceModifier.size(52.dp).background(c.acento).cornerRadius(26.dp)
                    .clickable(actionRunCallback<WidgetControl>(actionParametersOf(WidgetControl.ORDEN to WidgetControl.TOGGLE))),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    ImageProvider(if (estado.playing) R.drawable.ic_pause else R.drawable.ic_play),
                    ctx.getString(if (estado.playing) R.string.pausar else R.string.reproducir),
                    GlanceModifier.size(24.dp),
                    colorFilter = ColorFilter.tint(c.sobreAcento),
                )
            }
            Spacer(GlanceModifier.width(4.dp))
            Boton(R.drawable.ic_skip_next, R.string.siguiente, WidgetControl.NEXT, c.texto)
        }
    }
}

/** Figma dibuja 44 dp; INV-06 pide 48. */
@Composable
private fun Boton(icono: Int, descripcion: Int, orden: String, color: ColorProvider) {
    Box(
        GlanceModifier.size(48.dp).cornerRadius(24.dp)
            .clickable(actionRunCallback<WidgetControl>(actionParametersOf(WidgetControl.ORDEN to orden))),
        contentAlignment = Alignment.Center,
    ) {
        Image(ImageProvider(icono), LocalContext.current.getString(descripcion), GlanceModifier.size(24.dp), colorFilter = ColorFilter.tint(color))
    }
}

/** Sin nada que mostrar: símbolo de Rola y toda la tarjeta abre la app (FR-012). */
@Composable
private fun RowScope.Vacio(c: Colores) {
    val ctx = LocalContext.current
    Hueco(R.drawable.ic_rola_marca, c.acento, c)
    Spacer(GlanceModifier.width(16.dp))
    Column(GlanceModifier.defaultWeight()) {
        Text(ctx.getString(R.string.widget_elige), style = TextStyle(c.texto, 16.sp, FontWeight.Medium), maxLines = 1)
        Spacer(GlanceModifier.height(2.dp))
        Text(ctx.getString(R.string.widget_toca_abrir), style = TextStyle(c.textoSuave, 13.sp), maxLines = 1)
    }
}

/** Recuadro de la portada sin imagen: respaldo de carátula (FR-014) o símbolo. */
@Composable
private fun Hueco(icono: Int, tinte: ColorProvider, c: Colores, modifier: GlanceModifier = GlanceModifier) {
    Box(modifier.size(PORTADA).background(c.hueco).cornerRadius(20.dp), contentAlignment = Alignment.Center) {
        Image(ImageProvider(icono), null, GlanceModifier.size(48.dp), colorFilter = ColorFilter.tint(tinte))
    }
}
