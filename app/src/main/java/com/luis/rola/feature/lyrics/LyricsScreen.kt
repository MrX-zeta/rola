package com.luis.rola.feature.lyrics

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.luis.rola.R
import com.luis.rola.core.designsystem.LocalReduceMotion
import com.luis.rola.core.designsystem.RolaMotion
import com.luis.rola.core.designsystem.RolaSpacing
import com.luis.rola.core.designsystem.RolaTheme
import com.luis.rola.core.designsystem.acento
import com.luis.rola.core.designsystem.enHorizontal
import com.luis.rola.core.designsystem.elevado
import com.luis.rola.core.designsystem.esqueleto
import com.luis.rola.core.designsystem.pill
import com.luis.rola.core.designsystem.lyricLine
import com.luis.rola.core.designsystem.time
import com.luis.rola.core.designsystem.lyricLineActive
import com.luis.rola.core.lyrics.FUENTE_LRCLIB
import com.luis.rola.core.lyrics.DESFASE_MAX_MS
import com.luis.rola.core.lyrics.LrcLine
import com.luis.rola.core.lyrics.SavedLyrics
import com.luis.rola.core.lyrics.activeLine
import com.luis.rola.core.lyrics.needsChange
import com.luis.rola.core.media.PlayerState
import com.luis.rola.feature.player.CoverColors
import com.luis.rola.feature.player.PlaybackControls
import com.luis.rola.feature.player.SeekBar
import kotlinx.coroutines.delay
import kotlin.math.abs

/** Tiempo sin tocar tras el que la letra vuelve a seguir la canción (FR-011). */
private const val PAUSA_SEGUIMIENTO_MS = 4_000L

/** Ancho (fracción) y opacidad de cada barra del esqueleto; la del centro hace de línea activa. */
private val BARRAS = listOf(0.85f to 0.10f, 0.55f to 0.16f, 0.95f to 0.30f, 0.70f to 0.16f, 0.45f to 0.10f)

/**
 * Letras (SCR-60, 38:1574 / 51:4780): color de la carátula como Reproduciendo (FR-015), sin ⋮ (FR-016).
 * Tocar una línea no mueve la canción (FR-012).
 */
@Composable
fun LyricsScreen(
    state: PlayerState,
    colors: CoverColors,
    position: State<Long>,
    ui: LyricsUiState,
    onClose: () -> Unit,
    onToggle: () -> Unit,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onPickFolder: () -> Unit = {},
    onSearchOnline: () -> Unit = {},
    onChange: () -> Unit = {},
    onOffset: (Int) -> Unit = {},
    lrclibEnabled: Boolean = false,
    onShuffle: () -> Unit = {},
    onPrevious: () -> Unit = {},
    onNext: () -> Unit = {},
    onRepeat: () -> Unit = {},
) {
    val song = state.current ?: return
    val c = colors
    Box(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).testTag("letras")) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(c.container, c.container.copy(alpha = 0f)))),
        )
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = RolaSpacing.xs), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClose) {
                    Icon(painterResource(R.drawable.ic_cerrar), stringResource(R.string.cerrar_letra), tint = c.content)
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        song.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = c.content,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        song.artist ?: stringResource(R.string.artista_desconocido),
                        style = MaterialTheme.typography.bodySmall,
                        color = c.contentVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.size(48.dp)) // lugar del ⋮ (FR-016)
            }
            val lineas = @Composable { m: Modifier -> Box(m) {
                if (ui is LyricsUiState.Searching) LinesSkeleton(c)
                if (ui is LyricsUiState.NotFound) NotFound(c, onPickFolder, onSearchOnline)
                if (ui is LyricsUiState.Showing) {
                    if (ui.lyrics.instrumental) {
                        Text(
                            stringResource(R.string.letra_instrumental),
                            Modifier.align(Alignment.Center).padding(horizontal = 28.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = c.contentVariant,
                            textAlign = TextAlign.Center,
                        )
                    } else {
                        Lines(ui.lyrics, position, c)
                    }
                }
            } }
            val controles = @Composable {
            if (ui is LyricsUiState.Showing && !ui.lyrics.instrumental) {
                val chip = c.contentVariant
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = RolaSpacing.xl, vertical = RolaSpacing.xs),
                    horizontalArrangement = Arrangement.spacedBy(RolaSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlineChip(stringResource(if (ui.lyrics.source == FUENTE_LRCLIB) R.string.fuente_lrclib else R.string.fuente_telefono), chip, chip.copy(alpha = 0.5f))
                    OutlineChip(stringResource(if (ui.lyrics.lyrics.synced) R.string.letra_sincronizada else R.string.letra_solo_texto), chip, chip.copy(alpha = 0.5f))
                    Spacer(Modifier.weight(1f))
                    // Solo si la duración de la letra no coincide con la canción (DEC-10) y LRCLIB está encendido (DEC-11).
                    if (lrclibEnabled && ui.lyrics.source == FUENTE_LRCLIB && needsChange(song.durationMs, ui.lyrics.durationS)) {
                        TextButton(onChange, Modifier.heightIn(min = 48.dp).testTag("cambiar_letra")) {
                            Text(stringResource(R.string.cambiar_letra), color = c.accent, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                if (ui.lyrics.lyrics.synced) Offset(ui.lyrics.offsetMs, c, onOffset)
            }
            SeekBar(position, state.durationMs, c, onSeek, Modifier.padding(horizontal = RolaSpacing.xl))
            // El botón asoma entre los dos tiempos, como en Figma; los modos quedan justo debajo de ellos.
            PlaybackControls(
                state, c, onShuffle, onPrevious, onToggle, onNext, onRepeat,
                Modifier.padding(horizontal = RolaSpacing.xl).offset(y = -RolaSpacing.xs),
                playSize = 56.dp,
            )
            }
            if (enHorizontal()) {
                // Acostado (DEC-38): las líneas llenan el ancho que sobra y los controles van en una columna a la derecha.
                Row(Modifier.weight(1f)) {
                    lineas(Modifier.weight(1f).fillMaxHeight())
                    Column(Modifier.width(360.dp).fillMaxHeight(), verticalArrangement = Arrangement.Bottom) { controles() }
                }
            } else {
                lineas(Modifier.weight(1f).fillMaxWidth())
                controles()
            }
        }
    }
}

/** Mientras se busca (DEC-39): barras en el lugar de las líneas y con su mismo paso (30 + 18 dp; la activa, 36 + 18). */
@Composable
private fun LinesSkeleton(c: CoverColors) {
    val descripcion = stringResource(R.string.buscando_letra)
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = 28.dp, end = 28.dp, top = RolaSpacing.xl + RolaSpacing.xxs)
            .testTag("esqueleto_letra")
            .semantics {
                contentDescription = descripcion
                liveRegion = LiveRegionMode.Polite
            },
        verticalArrangement = Arrangement.spacedBy(26.dp),
    ) {
        BARRAS.forEachIndexed { i, (ancho, alfa) ->
            Box(
                Modifier
                    .fillMaxWidth(ancho)
                    .height(if (i == BARRAS.size / 2) 28.dp else 22.dp)
                    .esqueleto(MaterialTheme.shapes.extraSmall, c.content.copy(alpha = alfa)),
            )
        }
    }
}

@Composable
private fun Lines(lyrics: SavedLyrics, position: State<Long>, c: CoverColors) {
    val reduce = LocalReduceMotion.current
    val lista = rememberLazyListState()
    val lines = lyrics.lyrics.lines
    // Solo recompone cuando cambia la línea, no en cada cuadro de la posición.
    val activa by remember(lyrics) {
        derivedStateOf { if (lyrics.lyrics.synced) activeLine(lines, position.value, lyrics.offsetMs) else -1 }
    }
    // Arrastrar a mano pausa el seguimiento; vuelve tras 4 s sin tocar (FR-011).
    // Sobrevive al giro (DEC-38); si vuelve «sin seguir», la cuenta de la pausa empieza de nuevo.
    var siguiendo by rememberSaveable { mutableStateOf(true) }
    var ultimoArrastre by remember { mutableLongStateOf(if (siguiendo) 0L else System.nanoTime()) }
    LaunchedEffect(lista) {
        lista.interactionSource.interactions.collect {
            if (it is DragInteraction.Start) siguiendo = false
            if (it is DragInteraction.Stop || it is DragInteraction.Cancel) ultimoArrastre = System.nanoTime()
        }
    }
    LaunchedEffect(ultimoArrastre) {
        if (ultimoArrastre == 0L) return@LaunchedEffect
        delay(PAUSA_SEGUIMIENTO_MS)
        siguiendo = true
    }
    LaunchedEffect(activa, siguiendo) {
        if (!siguiendo || activa < 0) return@LaunchedEffect
        // La activa queda a un tercio del alto: se ven las que vienen.
        val destino = lista.layoutInfo.viewportSize.height / 3
        val visible = lista.layoutInfo.visibleItemsInfo.firstOrNull { it.index == activa }
        when {
            reduce || visible == null -> {
                lista.scrollToItem(activa)
                lista.scrollBy(-destino.toFloat())
            }
            else -> lista.animateScrollBy((visible.offset - destino).toFloat(), tween(RolaMotion.LENTA, easing = RolaMotion.EaseOut))
        }
    }
    LazyColumn(
        Modifier.fillMaxSize().testTag("lineas"),
        state = lista,
        contentPadding = PaddingValues(start = 28.dp, end = 28.dp, top = RolaSpacing.xl, bottom = RolaSpacing.xxl),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        itemsIndexed(lines) { i, line -> Line(line, i, activa, lyrics.lyrics.synced, c, reduce) }
    }
}

@Composable
private fun Line(line: LrcLine, i: Int, activa: Int, synced: Boolean, c: CoverColors, reduce: Boolean) {
    val esActiva = i == activa
    // Atenuadas por distancia a la activa, como Figma (0.7 junto a ella, 0.35 lejos).
    val alfa = when {
        !synced -> 0.85f
        activa < 0 -> 0.5f
        else -> when (abs(i - activa)) {
            1 -> 0.7f
            2 -> 0.55f
            else -> 0.35f
        }
    }
    val color by animateColorAsState(
        if (esActiva) c.accent else c.content.copy(alpha = alfa),
        if (reduce) snap() else tween(RolaMotion.MEDIA, easing = RolaMotion.EaseOut),
        label = "linea",
    )
    Text(
        line.text,
        Modifier
            .fillMaxWidth()
            .testTag(if (esActiva) "lineaActiva" else "linea")
            // El lector anuncia la nueva línea sin cortar lo que dice (FR-074).
            .then(if (esActiva) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier),
        style = if (esActiva) MaterialTheme.typography.lyricLineActive else MaterialTheme.typography.lyricLine,
        color = color,
    )
}

/** «Sin letra» (SCR-63, 38:1634): el único lugar de Letras con relieve (DEC-27, FR-071). */
@Composable
private fun NotFound(c: CoverColors, onPickFolder: () -> Unit, onSearchOnline: () -> Unit) {
    val fondo = MaterialTheme.colorScheme.surfaceContainer
    val pastilla = MaterialTheme.shapes.pill
    val boton = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = RolaSpacing.xxl).testTag("sin_letra"),
        verticalArrangement = Arrangement.spacedBy(RolaSpacing.md, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(112.dp).elevado(CircleShape).background(fondo, CircleShape), Alignment.Center) {
            Icon(painterResource(R.drawable.ic_lyrics), null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(
            stringResource(R.string.sin_letra_titulo),
            style = MaterialTheme.typography.headlineSmall,
            color = c.content,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { heading() },
        )
        Text(stringResource(R.string.sin_letra_texto), style = MaterialTheme.typography.bodyLarge, color = c.contentVariant, textAlign = TextAlign.Center)
        Button(
            onPickFolder,
            Modifier.padding(top = RolaSpacing.xs).heightIn(min = 52.dp).acento(pastilla),
            shape = pastilla,
            colors = ButtonDefaults.buttonColors(RolaTheme.colors.accent, RolaTheme.colors.onAccent),
        ) {
            Icon(painterResource(R.drawable.ic_folder), null, Modifier.size(20.dp))
            Text(stringResource(R.string.elegir_carpeta), style = boton, modifier = Modifier.padding(start = RolaSpacing.xs))
        }
        Button(
            onSearchOnline,
            Modifier.heightIn(min = 52.dp).elevado(pastilla),
            shape = pastilla,
            colors = ButtonDefaults.buttonColors(fondo, MaterialTheme.colorScheme.onSurface),
        ) {
            Icon(painterResource(R.drawable.ic_globe), null, Modifier.size(20.dp))
            Text(stringResource(R.string.buscar_en_internet), style = boton, modifier = Modifier.padding(start = RolaSpacing.xs))
        }
    }
}

/** Desfase del usuario en pasos de medio segundo, ±10 s (DEC-10). */
@Composable
private fun Offset(offsetMs: Int, c: CoverColors, onOffset: (Int) -> Unit) {
    val valor = "%+.1f s".format(java.util.Locale.US, offsetMs / 1000f)
    Row(
        Modifier
            .padding(horizontal = RolaSpacing.xl, vertical = RolaSpacing.xxs)
            .fillMaxWidth()
            .background(c.container, MaterialTheme.shapes.medium)
            .padding(horizontal = RolaSpacing.xxs)
            .testTag("desfase"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton({ onOffset(-LyricsViewModel.DESFASE_PASO_MS) }, enabled = offsetMs > -DESFASE_MAX_MS) {
            Icon(painterResource(R.drawable.ic_remove), stringResource(R.string.desfase_atrasar), tint = c.content)
        }
        Column(
            Modifier.weight(1f).semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.desfase), style = MaterialTheme.typography.labelSmall, color = c.contentVariant)
            Text(valor, style = MaterialTheme.typography.time, color = c.content)
        }
        IconButton({ onOffset(LyricsViewModel.DESFASE_PASO_MS) }, enabled = offsetMs < DESFASE_MAX_MS) {
            Icon(painterResource(R.drawable.ic_add), stringResource(R.string.desfase_adelantar), tint = c.content)
        }
    }
}

/** Chip de contorno (fuente y tipo, 38:1574; también en SCR-62). */
@Composable
internal fun OutlineChip(text: String, textColor: Color, borderColor: Color) {
    Text(
        text,
        Modifier
            .border(1.dp, borderColor, MaterialTheme.shapes.small)
            .padding(horizontal = 10.dp, vertical = RolaSpacing.xxs),
        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = textColor,
    )
}
