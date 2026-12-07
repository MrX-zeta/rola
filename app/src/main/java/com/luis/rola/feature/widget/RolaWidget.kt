package com.luis.rola.feature.widget

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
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
import androidx.glance.layout.fillMaxWidth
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
import com.luis.rola.feature.player.CoverColors
import com.luis.rola.feature.player.coverColors
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import androidx.glance.color.ColorProvider as DiaNoche

/** El sistema lo crea y lo actualiza (res/xml/rola_widget_info.xml). */
class RolaWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = RolaWidget()
}

/** Carátula más grande (completo a 360 dp); se pide a este tamaño y se dibuja a la medida de [widgetLayout]. */
private val PORTADA = 122.dp

/** Widget SCR-80 (Figma 112:3470 / claro 112:3549). Plano, sin animaciones (FR-060). RolaApp lo redibuja al cambiar algo. */
class RolaWidget : GlanceAppWidget() {

    // Cada tamaño que da el inicio se dibuja aparte: así la carátula se achica antes que los botones.
    override val sizeMode = SizeMode.Exact

    private class Datos(val estado: WidgetState, val portada: Bitmap?, val colores: Colores, val boton: Principal)

    // Glance reutiliza la sesión abierta sin volver a llamar a provideGlance: los cambios llegan como flujo.
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val container = (context.applicationContext as RolaApp).container
        val datos = combine(container.nowPlaying, container.preferences.theme) { now, tema ->
            val permiso = context.hasMusicPermission()
            val songs = if (permiso) container.songs.first() else emptyList()
            // La que sonaría al restaurar: si la guardada ya no existe, la siguiente (DEC-31).
            val guardada = container.playback.load()?.keepExisting(songs.map { it.id }.toSet())?.let { it.ids[it.progress.index] }
            val estado = widgetState(now, guardada, songs, permiso)
            val portada = (estado as? WidgetState.Playing)?.let { portada(context, it.song) }
            Datos(estado, portada, Colores(tema), principal(tema, portada))
        }
        val inicial = datos.first()
        provideContent {
            val d by datos.collectAsState(inicial)
            Tarjeta(d.estado, d.portada, d.colores, d.boton)
        }
    }

    /** Al tamaño más grande en que se dibuja (FR-031); esquinas en el bitmap porque cornerRadius no recorta en Android 11. */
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

/** Colores del tema elegido en Ajustes; «Sistema» sigue el modo del teléfono (FR-003). */
private class Colores(private val tema: ThemeMode) {
    private fun rol(f: (ColorScheme) -> Color): ColorProvider = tema.segun { f(it.esquema) }

    val tarjeta = rol { it.surfaceContainer }
    val hueco = rol { it.surface }
    val texto = rol { it.onSurface }
    val textoSuave = rol { it.onSurfaceVariant }
    val acento = ColorProvider(RolaColors().accent)
}

/** Un color por modo; «Sistema» deja que el teléfono elija entre los dos. */
private fun ThemeMode.segun(f: (Modo) -> Color): ColorProvider = when (this) {
    ThemeMode.DARK -> ColorProvider(f(Modo.OSCURO))
    ThemeMode.LIGHT -> ColorProvider(f(Modo.CLARO))
    ThemeMode.SYSTEM -> DiaNoche(day = f(Modo.CLARO), night = f(Modo.OSCURO))
}

private enum class Modo(val esquema: ColorScheme) { OSCURO(RolaDarkColors), CLARO(RolaLightColors) }

/** Botón reproducir/pausa: el color de la carátula, como el mini reproductor; sin carátula, el lima (PEND-08 ampliado). */
private class Principal(val fondo: ColorProvider, val icono: ColorProvider)

private fun principal(tema: ThemeMode, portada: Bitmap?): Principal {
    val porModo = Modo.entries.associateWith { m ->
        val e = m.esquema
        val lima = CoverColors(
            e.surfaceContainer, e.primary, e.onPrimary, e.onSurface, e.onSurfaceVariant, e.outline,
            play = RolaColors().accent, onPlay = RolaColors().onAccent,
        )
        portada?.let { coverColors(it, lima, oscuro = m == Modo.OSCURO) } ?: lima
    }
    return Principal(tema.segun { porModo.getValue(it).play }, tema.segun { porModo.getValue(it).onPlay })
}

private val abrirApp: Action get() = actionStartActivity<MainActivity>()

@Composable
private fun Tarjeta(estado: WidgetState, portada: Bitmap?, c: Colores, boton: Principal) {
    val tam = LocalSize.current
    val alto = altoTarjeta(tam.height)
    val l = widgetLayout(tam.width, alto)
    val relleno = if (l.medium) 12.dp else 14.dp
    // Si el inicio deja estirarlo más de 2 filas, la tarjeta se queda arriba con el alto de 2 y el resto es transparente (sin clic).
    Box(GlanceModifier.fillMaxSize(), contentAlignment = Alignment.TopStart) {
    Box(
        GlanceModifier.fillMaxWidth().height(alto).background(c.tarjeta).cornerRadius(28.dp)
            .then(if (estado !is WidgetState.Playing) GlanceModifier.clickable(abrirApp) else GlanceModifier),
    ) {
        Row(
            GlanceModifier.fillMaxSize().padding(start = relleno, end = if (l.medium) 12.dp else 16.dp, top = relleno, bottom = relleno),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when (estado) {
                is WidgetState.Playing -> Cancion(estado, portada, c, boton, l)
                WidgetState.Empty -> Vacio(c, l)
            }
        }
        if (!l.medium) { // en el mediano no cabe el logo (Figma)
            Box(GlanceModifier.fillMaxSize().padding(top = 14.dp, end = 16.dp), contentAlignment = Alignment.TopEnd) {
                Image(ImageProvider(R.drawable.ic_rola_marca), null, GlanceModifier.size(18.dp), colorFilter = ColorFilter.tint(c.acento))
            }
        }
    }
    }
}

@Composable
private fun RowScope.Cancion(estado: WidgetState.Playing, portada: Bitmap?, c: Colores, boton: Principal, l: WidgetLayout) {
    if (portada != null) {
        Image(ImageProvider(portada), null, GlanceModifier.size(l.cover).clickable(abrirApp))
    } else {
        Hueco(R.drawable.ic_music_note, c.textoSuave, c, l.cover, GlanceModifier.clickable(abrirApp))
    }
    if (l.medium) {
        Spacer(GlanceModifier.width(12.dp))
        Titulo(estado, c, GlanceModifier.defaultWeight())
        Spacer(GlanceModifier.width(8.dp))
        Controles(estado, c, boton, medium = true)
    } else {
        Spacer(GlanceModifier.width(16.dp))
        Column(GlanceModifier.defaultWeight()) {
            Titulo(estado, c, GlanceModifier.padding(end = 20.dp)) // que el título no pase bajo el logo
            Spacer(GlanceModifier.height(10.dp))
            Controles(estado, c, boton, medium = false)
        }
    }
}

@Composable
private fun Titulo(estado: WidgetState.Playing, c: Colores, modifier: GlanceModifier) {
    val ctx = LocalContext.current
    val song = estado.song
    val artista = song.artist ?: ctx.getString(R.string.artista_desconocido)
    Column(modifier.clickable(abrirApp).semantics { contentDescription = ctx.getString(R.string.widget_cancion, song.title, artista) }) {
        Text(song.title, style = TextStyle(c.texto, 16.sp, FontWeight.Medium), maxLines = 1)
        Spacer(GlanceModifier.height(2.dp))
        Text(artista, style = TextStyle(c.textoSuave, 13.sp), maxLines = 1)
    }
}

/** Siempre los tres, enteros: 48 + 52 + 48 dp (mediano 48 × 3). Zonas táctiles de 48 dp aunque el círculo sea de 44 (INV-06). */
@Composable
private fun Controles(estado: WidgetState.Playing, c: Colores, boton: Principal, medium: Boolean) {
    val ctx = LocalContext.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Boton(R.drawable.ic_skip_previous, R.string.anterior, WidgetControl.PREVIOUS, c.texto)
        Box(
            GlanceModifier.size(if (medium) 48.dp else 52.dp)
                .clickable(actionRunCallback<WidgetControl>(actionParametersOf(WidgetControl.ORDEN to WidgetControl.TOGGLE))),
            contentAlignment = Alignment.Center,
        ) {
            val circulo = if (medium) 44.dp else 52.dp
            Box(GlanceModifier.size(circulo).background(boton.fondo).cornerRadius(circulo / 2), contentAlignment = Alignment.Center) {
                Image(
                    ImageProvider(if (estado.playing) R.drawable.ic_pause else R.drawable.ic_play),
                    ctx.getString(if (estado.playing) R.string.pausar else R.string.reproducir),
                    GlanceModifier.size(24.dp),
                    colorFilter = ColorFilter.tint(boton.icono),
                )
            }
        }
        Boton(R.drawable.ic_skip_next, R.string.siguiente, WidgetControl.NEXT, c.texto)
    }
}

/** Figma dibuja 44 dp (36 en el mediano angosto); INV-06 pide 48 de zona táctil. */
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
private fun RowScope.Vacio(c: Colores, l: WidgetLayout) {
    val ctx = LocalContext.current
    Hueco(R.drawable.ic_rola_marca, c.acento, c, l.cover)
    Spacer(GlanceModifier.width(if (l.medium) 12.dp else 16.dp))
    Column(GlanceModifier.defaultWeight()) {
        Text(ctx.getString(R.string.widget_elige), style = TextStyle(c.texto, 16.sp, FontWeight.Medium), maxLines = 1)
        Spacer(GlanceModifier.height(2.dp))
        Text(ctx.getString(R.string.widget_toca_abrir), style = TextStyle(c.textoSuave, 13.sp), maxLines = 1)
    }
}

/** Recuadro de la carátula sin imagen: respaldo de carátula (FR-014) o símbolo. */
@Composable
private fun Hueco(icono: Int, tinte: ColorProvider, c: Colores, lado: Dp, modifier: GlanceModifier = GlanceModifier) {
    // Esquinas como las de la carátula: 20 dp a 122.
    Box(modifier.size(lado).background(c.hueco).cornerRadius(lado * 0.16f), contentAlignment = Alignment.Center) {
        Image(ImageProvider(icono), null, GlanceModifier.size(lado * 0.4f), colorFilter = ColorFilter.tint(tinte))
    }
}
