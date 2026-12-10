package com.luis.rola.feature.player

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import com.luis.rola.core.data.Song
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.Role
import com.luis.rola.core.designsystem.RolaTheme
import com.luis.rola.core.designsystem.enHorizontal
import com.luis.rola.R
import com.luis.rola.core.designsystem.LocalReduceMotion
import com.luis.rola.core.designsystem.RolaMotion
import com.luis.rola.core.designsystem.RolaSpacing
import com.luis.rola.core.designsystem.timeSmall
import com.luis.rola.core.media.PlayerState
import com.luis.rola.core.media.Repeat
import com.luis.rola.core.media.SleepTimerOption
import com.luis.rola.core.media.formatDuration
import com.luis.rola.feature.library.Cover
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlin.math.sign

/**
 * Reproduciendo (SCR-51, nodos 36:1465 y 51:4482). Plana (DEC-27): la portada no lleva sombra.
 * Corazón de favoritas sobre la portada (DEC-29). «Añadir a una lista» junto al título. La portada y el chip «Letra» abren Letras (FR-001); sin ⋮ (FR-016).
 */
@Composable
fun NowPlayingScreen(
    state: PlayerState,
    colors: CoverColors,
    position: State<Long>,
    onClose: () -> Unit,
    onToggle: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onShuffle: () -> Unit,
    onRepeat: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenTimer: () -> Unit,
    modifier: Modifier = Modifier,
    favorite: Boolean = false,
    onToggleFavorite: () -> Unit = {},
    onAddToPlaylist: () -> Unit = {},
    onOpenLyrics: () -> Unit = {},
) {
    val song = state.current ?: return
    val c = colors
    val reduce = LocalReduceMotion.current
    val fondo = MaterialTheme.colorScheme.background
    Box(modifier.fillMaxSize().background(fondo).testTag("reproduciendo")) {
        // Fondo dinámico desde la portada (FR-039).
        Box(
            Modifier
                .fillMaxWidth()
                .height(560.dp)
                .background(Brush.verticalGradient(listOf(c.container, c.container.copy(alpha = 0f)))),
        )
        val encabezado = @Composable {
            Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = RolaSpacing.xs), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClose) {
                    Icon(painterResource(R.drawable.ic_cerrar), stringResource(R.string.cerrar_reproductor), tint = c.content)
                }
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.reproduciendo_desde), style = MaterialTheme.typography.timeSmall, color = c.contentVariant)
                    Text(
                        state.source ?: stringResource(R.string.nav_biblioteca),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = c.content,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.size(48.dp)) // lugar del ⋮ sin menú todavía (FR-016): mantiene el origen centrado
            }
        }
        val portada = @Composable { m: Modifier ->
            Box(m, contentAlignment = Alignment.Center) {
                Box(Modifier.aspectRatio(1f)) {
                    SwipeableCover(
                        song,
                        state.hasNext,
                        onNext,
                        onPrevious,
                        Modifier.fillMaxSize().clickable(onClickLabel = stringResource(R.string.ver_letra), onClick = onOpenLyrics),
                    )
                    FavoriteButton(favorite, onToggleFavorite, Modifier.align(Alignment.BottomStart).padding(14.dp))
                    LyricsChip(onOpenLyrics, Modifier.align(Alignment.BottomEnd).padding(14.dp))
                }
            }
        }
        val controles = @Composable {
            // Título y «Añadir a una lista» a la derecha (36:1465, FR-041).
            Row(Modifier.padding(start = RolaSpacing.xxl, end = RolaSpacing.md), verticalAlignment = Alignment.CenterVertically) {
                // Al cambiar de canción, título y artista se funden (DEC-28 `reproduciendo`).
                AnimatedContent(
                    song,
                    Modifier.weight(1f),
                    transitionSpec = {
                        fadeIn(tween(if (reduce) RolaMotion.REDUCIDA else RolaMotion.TEXTO_CANCION))
                            .togetherWith(fadeOut(tween(RolaMotion.RAPIDA)))
                    },
                    contentKey = { it.id },
                    label = "texto_cancion",
                ) { s ->
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(s.title, style = MaterialTheme.typography.headlineMedium, color = c.content, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            s.artist ?: stringResource(R.string.artista_desconocido),
                            style = MaterialTheme.typography.bodyLarge,
                            color = c.contentVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(onAddToPlaylist) {
                    Icon(painterResource(R.drawable.ic_playlist_add), stringResource(R.string.anadir_a_lista), tint = c.content)
                }
            }
            SeekBar(
                position,
                state.durationMs,
                c,
                onSeek,
                Modifier.padding(start = RolaSpacing.xxl, end = RolaSpacing.xxl, top = RolaSpacing.xxs),
            )
            PlaybackControls(
                state, c, onShuffle, onPrevious, onToggle, onNext, onRepeat,
                Modifier.padding(start = RolaSpacing.xl, end = RolaSpacing.xl, top = RolaSpacing.md),
            )
            Row(
                Modifier.fillMaxWidth().padding(start = 40.dp, end = 40.dp, top = RolaSpacing.lg, bottom = RolaSpacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val timerDesc = when {
                    state.timer == SleepTimerOption.END_OF_SONG -> stringResource(R.string.temporizador_al_terminar)
                    state.timerEndsAtMs != null -> stringResource(
                        R.string.temporizador_activo,
                        formatDuration(state.timerEndsAtMs - SystemClock.elapsedRealtime()),
                    )
                    else -> stringResource(R.string.temporizador)
                }
                ModeButton(R.drawable.ic_timer, timerDesc, state.timer != SleepTimerOption.OFF, c, onOpenTimer, responde = false)
                IconButton(onOpenQueue) {
                    Icon(painterResource(R.drawable.ic_queue), stringResource(R.string.abrir_cola), tint = c.contentVariant)
                }
            }
        }
        if (enHorizontal()) {
            // Acostado (DEC-38): portada cuadrada con todo el alto a la izquierda; a la derecha, lo demás.
            Row(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                portada(Modifier.fillMaxHeight().padding(start = RolaSpacing.xl, top = RolaSpacing.md, bottom = RolaSpacing.md))
                Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) {
                    encabezado()
                    Column { controles() }
                }
            }
        } else {
            Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                encabezado()
                // La portada toma el alto que sobra (cuadrada, lo más grande que quepa): los controles quedan abajo (FR-007).
                portada(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = RolaSpacing.xxl, end = RolaSpacing.xxl, top = RolaSpacing.sm, bottom = RolaSpacing.xl),
                )
                controles()
            }
        }
    }
}

/**
 * Portada plana (DEC-27) que se desliza a los lados para siguiente/anterior con el umbral de la mini tarjeta (FR-049).
 * Sigue al dedo y, al soltar, sale por su lado y entra la nueva en fundido, o vuelve con un resorte.
 * Con reducir movimiento no se mueve: el gesto solo cambia la canción.
 */
@Composable
private fun SwipeableCover(song: Song, hasNext: Boolean, onNext: () -> Unit, onPrevious: () -> Unit, modifier: Modifier) {
    val reduce = LocalReduceMotion.current
    val density = LocalDensity.current.density
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val entrada = remember { Animatable(1f) }
    var arrastre by remember { mutableFloatStateOf(0f) }
    var ancho by remember { mutableIntStateOf(1) }
    val actual by rememberUpdatedState(song.id)
    var deslizada by remember { mutableStateOf(false) }
    // Toques en la caja quieta y desplazamiento en la portada: la distancia no se mezcla con el movimiento.
    Box(
        modifier
            .onSizeChanged { ancho = it.width }
            .draggable(
                rememberDraggableState { d ->
                    arrastre += d
                    // Sin despachar: ningún salto llega después de la animación de soltar.
                    if (!reduce) scope.launch(start = CoroutineStart.UNDISPATCHED) { offsetX.snapTo(arrastre) }
                },
                Orientation.Horizontal,
                onDragStarted = { arrastre = 0f },
                onDragStopped = { v ->
                    if (swipeCommits(arrastre, v, ancho.toFloat(), density) && (arrastre > 0 || hasNext)) {
                        if (!reduce) offsetX.animateTo(sign(arrastre) * ancho, tween(200, easing = RolaMotion.EaseOut))
                        deslizada = true // la nueva entra sin fundido cruzado: la que salió no vuelve a dibujarse
                        val cambiar = if (arrastre < 0) onNext else onPrevious
                        entrarTrasDeslizar(cambiar, { actual }, offsetX, entrada, if (reduce) RolaMotion.REDUCIDA else RolaMotion.CARATULA)
                        deslizada = false
                    } else {
                        offsetX.animateTo(0f, RolaMotion.o(reduce, RolaMotion.resorte()))
                    }
                },
            ),
    ) {
        val capa = Modifier.fillMaxSize().graphicsLayer {
            translationX = offsetX.value
            alpha = entrada.value
        }
        val caratula = @Composable { s: Song -> Cover(s, Modifier.fillMaxSize().testTag("caratula"), shape = MaterialTheme.shapes.extraLarge) }
        // Con botones, la nueva entra con fundido cruzado sobre la anterior (DEC-28 `reproduciendo`); tras deslizar,
        // la que salió ya no se dibuja: solo la actual, que entra con [entrada] (`deslizar_carátula`).
        if (deslizada) {
            Box(capa) { caratula(song) }
        } else {
            Crossfade(song, capa, tween(if (reduce) RolaMotion.REDUCIDA else RolaMotion.CARATULA), label = "caratula") { caratula(it) }
        }
    }
}

/** Aleatorio, anterior, reproducir/pausa, siguiente y repetir: la misma fila en Reproduciendo y en Letras (DEC-39). */
@Composable
internal fun PlaybackControls(
    state: PlayerState,
    c: CoverColors,
    onShuffle: () -> Unit,
    onPrevious: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onRepeat: () -> Unit,
    modifier: Modifier = Modifier,
    playSize: Dp = 80.dp,
) {
    Row(
        modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ModeButton(
            R.drawable.ic_shuffle,
            stringResource(if (state.shuffle) R.string.aleatorio_encendido else R.string.aleatorio_apagado),
            state.shuffle,
            c,
            onShuffle,
        )
        IconButton(onPrevious, Modifier.size(56.dp)) {
            Icon(painterResource(R.drawable.ic_skip_previous), stringResource(R.string.anterior), Modifier.size(36.dp), tint = c.content)
        }
        PlayButton(state.isPlaying, c, onToggle, playSize)
        IconButton(onNext, Modifier.size(56.dp), enabled = state.hasNext) {
            Icon(
                painterResource(R.drawable.ic_skip_next),
                stringResource(R.string.siguiente),
                Modifier.size(36.dp),
                tint = if (state.hasNext) c.content else c.content.copy(alpha = 0.38f),
            )
        }
        ModeButton(
            R.drawable.ic_repeat,
            stringResource(
                when (state.repeat) {
                    Repeat.OFF -> R.string.repetir_apagado
                    Repeat.ALL -> R.string.repetir_todo
                    Repeat.ONE -> R.string.repetir_una
                },
            ),
            state.repeat != Repeat.OFF,
            c,
            onRepeat,
            uno = state.repeat == Repeat.ONE,
        )
    }
}

/**
 * Botón de modo: [activo] con el acento de la portada; su descripción dice el estado (FR-016).
 * Con [responde] (repetir y aleatorio): pulso, vibración ligera y color con transición (DEC-28 `repetir_aleatorio`).
 * [uno]: el «1» de «repetir una», que entra creciendo encima del ícono; `null` si el botón no lo lleva.
 */
@Composable
private fun ModeButton(
    icon: Int,
    description: String,
    activo: Boolean,
    c: CoverColors,
    onClick: () -> Unit,
    responde: Boolean = true,
    uno: Boolean? = null,
) {
    val reduce = LocalReduceMotion.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val pulso = remember { Animatable(1f) }
    val tinte by animateColorAsState(
        if (activo) c.accent else c.contentVariant,
        tween(if (reduce) RolaMotion.REDUCIDA else RolaMotion.MODO_COLOR),
        label = "modo",
    )
    IconButton({
        onClick()
        if (!responde) return@IconButton
        haptic.performHapticFeedback(HapticFeedbackType.SegmentTick)
        // Cada toque retoma desde la escala actual: toques seguidos no se encolan.
        if (!reduce) {
            scope.launch {
                pulso.animateTo(RolaMotion.MODO_PULSO, tween(RolaMotion.MODO_PULSO_BAJA, easing = RolaMotion.EaseOut))
                pulso.animateTo(1f, RolaMotion.resorte())
            }
        }
    }) {
        Box(
            Modifier.graphicsLayer {
                scaleX = pulso.value
                scaleY = pulso.value
            },
        ) {
            Icon(painterResource(icon), description, tint = tinte)
            if (uno != null) {
                AnimatedVisibility(
                    uno,
                    enter = if (reduce) {
                        fadeIn(tween(RolaMotion.REDUCIDA))
                    } else {
                        fadeIn(tween(RolaMotion.UNO)) + scaleIn(tween(RolaMotion.UNO, easing = RolaMotion.EaseOut), RolaMotion.UNO_DESDE)
                    },
                    exit = fadeOut(tween(RolaMotion.RAPIDA)),
                ) {
                    Icon(painterResource(R.drawable.ic_repeat_digito), null, Modifier.testTag("repetir_uno"), tint = tinte)
                }
            }
        }
    }
}

/** Chip «Letra» sobre la portada (36:1465), con el mismo fondo que el corazón. */
@Composable
private fun LyricsChip(onClick: () -> Unit, modifier: Modifier) {
    val colors = RolaTheme.colors
    Row(
        modifier
            .defaultMinSize(minHeight = 48.dp) // objetivo táctil (INV-06); la píldora dibujada es más baja
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.ver_letra), onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.clip(MaterialTheme.shapes.extraLarge).background(colors.overCover).padding(horizontal = RolaSpacing.sm, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(painterResource(R.drawable.ic_lyrics), null, Modifier.size(16.dp), tint = colors.onOverCover)
            Text(stringResource(R.string.letra), style = MaterialTheme.typography.labelLarge, color = colors.onOverCover)
        }
    }
}

/**
 * Reproducir/pausa de la mini tarjeta y Reproduciendo (DEC-28 `reproducir_pausa`): el ícono entra con fundido y
 * crece; mientras se mantiene pulsado, el círculo baja con resorte y vuelve al soltar (sigue desde donde va).
 * Con reducir movimiento: solo fundido corto, sin escala.
 */
@Composable
internal fun PlayButton(isPlaying: Boolean, c: CoverColors, onToggle: () -> Unit, size: Dp = 80.dp, icono: Dp = size * 0.45f) {
    val reduce = LocalReduceMotion.current
    val toque = remember { MutableInteractionSource() }
    val pulsado by toque.collectIsPressedAsState()
    val escala by animateFloatAsState(if (pulsado && !reduce) RolaMotion.PULSADO else 1f, RolaMotion.resorte(), label = "pulsar")
    // Objetivo táctil de al menos 48 dp (INV-06) aunque el círculo de la tarjeta sea de 44.
    IconButton(onToggle, Modifier.size(maxOf(size, 48.dp)), interactionSource = toque) {
        Box(
            Modifier
                .size(size)
                .graphicsLayer {
                    scaleX = escala
                    scaleY = escala
                }
                .clip(CircleShape)
                .background(c.play),
            Alignment.Center,
        ) {
            AnimatedContent(
                isPlaying,
                transitionSpec = {
                    if (reduce) {
                        fadeIn(tween(RolaMotion.REDUCIDA)) togetherWith fadeOut(tween(RolaMotion.REDUCIDA))
                    } else {
                        (fadeIn(tween(RolaMotion.ICONO)) + scaleIn(tween(RolaMotion.ICONO, easing = RolaMotion.EaseOut), RolaMotion.ICONO_DESDE))
                            .togetherWith(fadeOut(tween(RolaMotion.RAPIDA)))
                    }
                },
                label = "reproducir",
            ) { sonando ->
                Icon(
                    painterResource(if (sonando) R.drawable.ic_pause else R.drawable.ic_play),
                    stringResource(if (sonando) R.string.pausar else R.string.reproducir),
                    Modifier.size(icono).testTag("reproducir_icono"), // dentro de la capa: las pruebas ven la escala
                    tint = c.onPlay,
                )
            }
        }
    }
}
