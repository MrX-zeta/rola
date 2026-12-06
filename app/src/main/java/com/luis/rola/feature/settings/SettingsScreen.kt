package com.luis.rola.feature.settings

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Switch
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.drawscope.Stroke
import com.luis.rola.core.designsystem.LocalReduceMotion
import com.luis.rola.core.designsystem.RolaMotion
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luis.rola.BuildConfig
import com.luis.rola.R
import com.luis.rola.core.data.ThemeMode
import com.luis.rola.core.data.TimeAgo
import com.luis.rola.core.data.timeAgo
import com.luis.rola.core.designsystem.RolaSpacing
import com.luis.rola.core.designsystem.RolaTheme
import com.luis.rola.core.designsystem.timeSmall
import com.luis.rola.core.media.SleepTimerOption
import com.luis.rola.core.media.formatDuration
import com.luis.rola.feature.player.SleepTimerSheet
import kotlinx.coroutines.delay

/**
 * Ajustes (SCR-70, Figma 40:1674 / claro 51:5129 y 40:1829 con LRCLIB resaltado). Plano (DEC-27).
 */
@Composable
fun SettingsScreen(
    /** `null` mientras se lee la preferencia: así no se ve un tema equivocado en el primer cuadro. */
    theme: ThemeMode?,
    lastScanAt: Long?,
    scanning: Boolean,
    timer: SleepTimerOption,
    timerEndsAtMs: Long?,
    onBack: () -> Unit,
    onTheme: (ThemeMode) -> Unit,
    onScan: () -> Unit,
    onTimer: (SleepTimerOption) -> Unit,
    onOpenDoc: (LegalDoc) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
    lrclibEnabled: Boolean = false,
    onLrclib: (Boolean) -> Unit = {},
    /** Viene de «Buscar en internet» con LRCLIB apagado (FR-047): el interruptor pulsa y queda marcado. */
    highlightLrclib: Boolean = false,
    /** Nombre de la carpeta de letras; `null` si no hay (FR-031). */
    lyricsFolder: String? = null,
    onLyricsFolder: () -> Unit = {},
    onClearHistory: () -> Unit = {},
    savedLyrics: Int = 0,
    savedLyricsKb: Int = 0,
    onSavedLyrics: () -> Unit = {},
    /** Ya hay un widget de Rola en el inicio (DEC-14). */
    hasWidget: Boolean = false,
    onAddWidget: () -> Unit = {},
) {
    var hojaTema by rememberSaveable { mutableStateOf(false) }
    var hojaTemporizador by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(contentPadding)) {
        BarraConVolver(stringResource(R.string.ajustes), onBack)
        Seccion(R.string.seccion_reproduccion)
        Tarjeta {
            Fila(
                R.drawable.ic_timer,
                R.string.temporizador_de_apagado,
                stringResource(R.string.temporizador_de_apagado_texto),
                valor = timerText(timer, timerEndsAtMs),
            ) { hojaTemporizador = true }
        }
        Seccion(R.string.seccion_biblioteca)
        Tarjeta {
            Fila(R.drawable.ic_refresh, R.string.escanear_medios, lastScanText(lastScanAt), ocupado = scanning, onClick = onScan)
            Divisor()
            Fila(R.drawable.ic_folder, R.string.carpeta_de_letras, lyricsFolder ?: stringResource(R.string.sin_carpeta), onClick = onLyricsFolder)
            Divisor()
            Fila(R.drawable.ic_delete, R.string.borrar_historial, stringResource(R.string.borrar_historial_texto), flecha = false, onClick = onClearHistory)
        }
        Seccion(R.string.seccion_letras)
        Tarjeta {
            FilaLrclib(lrclibEnabled, onLrclib, highlightLrclib)
            Divisor()
            Fila(
                R.drawable.ic_download,
                R.string.letras_descargadas,
                stringResource(R.string.letras_resumen_fila, pluralStringResource(R.plurals.n_letras, savedLyrics, savedLyrics), savedLyricsKb),
                onClick = onSavedLyrics,
            )
        }
        Seccion(R.string.seccion_apariencia)
        Tarjeta {
            Fila(R.drawable.ic_palette, R.string.tema, theme?.let { stringResource(it.label()) }) { hojaTema = true }
            Divisor()
            Fila(
                R.drawable.ic_widgets,
                R.string.agregar_widget,
                stringResource(if (hasWidget) R.string.widget_ya_esta else R.string.agregar_widget_texto),
                final = if (hasWidget) R.drawable.ic_check else null,
                onClick = onAddWidget,
            )
        }
        Seccion(R.string.seccion_acerca_de)
        Tarjeta {
            Fila(R.drawable.ic_document, R.string.terminos_y_condiciones) { onOpenDoc(LegalDoc.TERMS) }
            Divisor()
            Fila(R.drawable.ic_shield, R.string.aviso_de_privacidad) { onOpenDoc(LegalDoc.PRIVACY) }
            Divisor()
            Fila(R.drawable.ic_document, R.string.licencias) { onOpenDoc(LegalDoc.LICENSES) }
            Divisor()
            Fila(null, R.string.version, stringResource(R.string.version_rola, BuildConfig.VERSION_NAME))
        }
        Spacer(Modifier.height(40.dp))
    }
    if (hojaTema) {
        ThemeSheet(theme ?: ThemeMode.DARK, onChoose = { hojaTema = false; onTheme(it) }, onDismiss = { hojaTema = false })
    }
    if (hojaTemporizador) {
        SleepTimerSheet(timer, timerEndsAtMs, onStart = { hojaTemporizador = false; onTimer(it) }, onDismiss = { hojaTemporizador = false })
    }
}

/**
 * «Buscar letras en internet» con su interruptor (SCR-70/75, 40:1829). Resaltada: borde de acento que pulsa tres veces
 * y queda fijo; con «reducir movimiento» nace fijo (FR-047). Se desplaza a la vista.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FilaLrclib(activo: Boolean, onChange: (Boolean) -> Unit, resaltada: Boolean) {
    val c = MaterialTheme.colorScheme
    val reduce = LocalReduceMotion.current
    val alfaBorde = remember { Animatable(1f) }
    val traer = remember { BringIntoViewRequester() }
    LaunchedEffect(resaltada, reduce) {
        if (!resaltada) return@LaunchedEffect
        traer.bringIntoView()
        if (reduce) return@LaunchedEffect
        repeat(3) {
            alfaBorde.animateTo(0.3f, tween(300, easing = RolaMotion.EaseOut))
            alfaBorde.animateTo(1f, tween(300, easing = RolaMotion.EaseOut))
        }
    }
    val forma = MaterialTheme.shapes.medium // 20 dp: el borde queda dentro de la tarjeta de 24 dp
    Row(
        Modifier
            .bringIntoViewRequester(traer)
            .fillMaxWidth()
            .then(
                if (resaltada) {
                    Modifier
                        .clip(forma)
                        .background(c.primaryContainer)
                        .drawWithContent {
                            drawContent()
                            drawRoundRect(c.primary.copy(alpha = alfaBorde.value), cornerRadius = CornerRadius(20.dp.toPx()), style = Stroke(2.dp.toPx()))
                        }
                } else {
                    Modifier
                },
            )
            .toggleable(activo, role = Role.Switch, onValueChange = onChange)
            .testTag("lrclib")
            .padding(horizontal = RolaSpacing.md, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(RolaSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(40.dp).background(c.surface, CircleShape), Alignment.Center) {
            Icon(painterResource(R.drawable.ic_globe), null, Modifier.size(22.dp), tint = c.onSurface)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                stringResource(R.string.buscar_letras_internet),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = c.onSurface,
            )
            Text(stringResource(R.string.buscar_letras_internet_texto), style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        }
        Switch(activo, null)
    }
}

/** Flecha atrás y título (Figma «Barra superior» de SCR-70 a 74). */
@Composable
internal fun BarraConVolver(titulo: String, onBack: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().height(64.dp).padding(start = RolaSpacing.xs, end = RolaSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(RolaSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onBack) { Icon(painterResource(R.drawable.ic_arrow_back), stringResource(R.string.volver), tint = c.onSurface) }
        Text(titulo, Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, color = c.onSurface)
    }
}

@Composable
private fun Seccion(texto: Int) = Text(
    stringResource(texto),
    Modifier.padding(start = 28.dp, end = RolaSpacing.lg, top = 18.dp, bottom = RolaSpacing.xs).semantics { heading() },
    style = MaterialTheme.typography.timeSmall,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
)

@Composable
private fun Tarjeta(content: @Composable () -> Unit) = Column(
    Modifier.padding(horizontal = RolaSpacing.md).fillMaxWidth().clip(MaterialTheme.shapes.large).background(MaterialTheme.colorScheme.surfaceContainer),
) { content() }

@Composable
private fun Divisor() = HorizontalDivider(Modifier.padding(start = 72.dp), 1.dp, MaterialTheme.colorScheme.outline)

/** Fila de ajuste: ícono en círculo, título, subtítulo y a la derecha un valor, progreso o chevron (si se puede tocar). */
@Composable
private fun Fila(
    icono: Int?,
    titulo: Int,
    subtitulo: String? = null,
    valor: String? = null,
    ocupado: Boolean = false,
    /** Ícono en lugar del chevron (la palomita de «Ya está en tu inicio»). */
    final: Int? = null,
    flecha: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(enabled = !ocupado, role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = RolaSpacing.md, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(RolaSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) {
            Box(Modifier.size(40.dp).background(c.surface, CircleShape), Alignment.Center) {
                Icon(painterResource(icono), null, Modifier.size(22.dp), tint = c.onSurface)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(titulo), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = c.onSurface)
            if (subtitulo != null) Text(subtitulo, style = MaterialTheme.typography.bodyMedium, color = c.onSurfaceVariant)
        }
        when {
            ocupado -> CircularProgressIndicator(Modifier.size(24.dp), color = c.onSurfaceVariant, strokeWidth = 2.dp)
            final != null -> Icon(painterResource(final), null, Modifier.size(24.dp), tint = c.onSurfaceVariant)
            valor != null -> Text(valor, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = c.onSurfaceVariant)
            onClick != null && flecha -> Icon(painterResource(R.drawable.ic_chevron_forward), null, tint = c.onSurfaceVariant)
        }
    }
}

/** «Apagado», el tiempo que falta (cada segundo) o «Al terminar la canción» (FR-021). */
@Composable
private fun timerText(timer: SleepTimerOption, endsAtMs: Long?): String {
    val faltan by produceState(endsAtMs?.let { it - SystemClock.elapsedRealtime() }, endsAtMs) {
        while (endsAtMs != null) {
            value = (endsAtMs - SystemClock.elapsedRealtime()).coerceAtLeast(0)
            delay(1_000)
        }
    }
    return when {
        timer == SleepTimerOption.END_OF_SONG -> stringResource(R.string.temporizador_cancion)
        faltan != null -> formatDuration(faltan!!)
        else -> stringResource(R.string.temporizador_apagado)
    }
}

/** «Último escaneo: hace …» (se refresca cada minuto) o «Aún no has escaneado» (FR-043, FR-044). */
@Composable
private fun lastScanText(lastScanAt: Long?): String {
    if (lastScanAt == null) return stringResource(R.string.sin_escaneo)
    val ahora by produceState(System.currentTimeMillis(), lastScanAt) {
        while (true) {
            value = System.currentTimeMillis()
            delay(60_000)
        }
    }
    val hace = when (val t = timeAgo(ahora, lastScanAt)) {
        TimeAgo.Moment -> stringResource(R.string.hace_un_momento)
        is TimeAgo.Minutes -> pluralStringResource(R.plurals.hace_minutos, t.n, t.n)
        is TimeAgo.Hours -> pluralStringResource(R.plurals.hace_horas, t.n, t.n)
        is TimeAgo.Days -> pluralStringResource(R.plurals.hace_dias, t.n, t.n)
    }
    return stringResource(R.string.ultimo_escaneo, hace)
}

private fun ThemeMode.label() = when (this) {
    ThemeMode.SYSTEM -> R.string.tema_sistema
    ThemeMode.DARK -> R.string.tema_oscuro
    ThemeMode.LIGHT -> R.string.tema_claro
}

/** Hoja del tema con el estilo de la de ordenar (Figma 33:1070): elegir aplica y cierra (FR-011). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ThemeSheet(theme: ThemeMode, onChoose: (ThemeMode) -> Unit, onDismiss: () -> Unit) {
    val c = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismiss,
        Modifier.testTag("hoja_tema"),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = c.surface,
    ) {
        Column(Modifier.navigationBarsPadding().padding(bottom = RolaSpacing.xl)) {
            Text(
                stringResource(R.string.tema),
                Modifier.padding(start = RolaSpacing.xl, end = RolaSpacing.xl, bottom = RolaSpacing.xs),
                style = MaterialTheme.typography.titleLarge,
                color = c.onSurface,
            )
            Column(Modifier.selectableGroup()) {
                ThemeMode.entries.forEach { modo ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(theme == modo, role = Role.RadioButton) { onChoose(modo) }
                            .padding(horizontal = RolaSpacing.xl, vertical = RolaSpacing.xxs),
                        horizontalArrangement = Arrangement.spacedBy(RolaSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(theme == modo, null, colors = RadioButtonDefaults.colors(selectedColor = RolaTheme.colors.accent))
                        Text(
                            stringResource(modo.label()),
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = c.onSurface,
                        )
                    }
                }
            }
        }
    }
}
