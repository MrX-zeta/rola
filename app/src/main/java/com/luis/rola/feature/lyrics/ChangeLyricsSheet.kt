package com.luis.rola.feature.lyrics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.luis.rola.R
import com.luis.rola.core.designsystem.RolaSpacing
import com.luis.rola.core.designsystem.RolaTheme
import com.luis.rola.core.designsystem.esqueleto
import com.luis.rola.core.designsystem.pill
import com.luis.rola.core.designsystem.time
import com.luis.rola.core.designsystem.timeSmall
import com.luis.rola.core.lyrics.LrclibResult
import com.luis.rola.core.lyrics.durationDiff
import com.luis.rola.core.lyrics.needsChange
import com.luis.rola.core.media.formatDuration
import kotlin.math.abs

/**
 * «Cambiar letra» (SCR-62, 38:1771 / 51:5014): las versiones de LRCLIB de la más parecida a la menos, con su duración
 * y la diferencia con la canción. «Usar esta letra» la guarda con el desfase en cero.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeLyricsSheet(ui: ChangeUi, songDurationMs: Long, onUse: (LrclibResult) -> Unit, onDismiss: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val lista = ui as? ChangeUi.Ready // sin ella, todavía se busca
    var tocada by rememberSaveable { mutableStateOf<Long?>(null) }
    // La actual, si sigue en la lista; si no, la más parecida.
    val elegida = lista?.run { results.find { it.id == tocada } ?: results.find { it.id == currentId } ?: results.firstOrNull() }
    ModalBottomSheet(
        onDismiss,
        Modifier.testTag("hoja_cambiar_letra"),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = c.surface,
    ) {
        Column(Modifier.navigationBarsPadding().padding(bottom = RolaSpacing.xl)) {
            Text(
                stringResource(R.string.cambiar_letra),
                Modifier.padding(horizontal = RolaSpacing.xl, vertical = RolaSpacing.xxs),
                style = MaterialTheme.typography.titleLarge,
                color = c.onSurface,
            )
            Text(
                stringResource(R.string.cambiar_letra_texto, formatDuration(songDurationMs)),
                Modifier.padding(start = RolaSpacing.xl, end = RolaSpacing.xl, bottom = RolaSpacing.xs),
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant,
            )
            // El esqueleto siempre se mide: la hoja no cambia de alto al llegar las versiones (DEC-39). Cede alto antes que el botón.
            Box(Modifier.weight(1f, fill = false)) {
                VersionsSkeleton(visible = lista == null)
                when {
                    lista == null -> Unit
                    lista.results.isEmpty() -> Text(
                        stringResource(R.string.sin_otras_versiones),
                        Modifier.padding(horizontal = RolaSpacing.xl, vertical = RolaSpacing.md),
                        style = MaterialTheme.typography.bodyLarge,
                        color = c.onSurfaceVariant,
                    )
                    else -> LazyColumn(Modifier.matchParentSize().selectableGroup()) {
                        items(lista.results, key = { it.id }) { r -> Version(r, songDurationMs, r.id == elegida?.id) { tocada = r.id } }
                    }
                }
            }
            Button(
                { elegida?.let(onUse) },
                Modifier.padding(horizontal = RolaSpacing.xl).padding(top = RolaSpacing.xs).fillMaxWidth().heightIn(min = 52.dp),
                enabled = elegida != null,
                shape = MaterialTheme.shapes.pill,
                colors = ButtonDefaults.buttonColors(RolaTheme.colors.accent, RolaTheme.colors.onAccent),
            ) {
                Text(stringResource(R.string.usar_esta_letra), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

/** Cuatro filas con la forma de [Version]; con [visible] en falso solo guardan el alto. */
@Composable
private fun VersionsSkeleton(visible: Boolean) {
    val s = MaterialTheme.shapes
    val descripcion = stringResource(R.string.buscando_versiones)
    val barra = @Composable { ancho: Dp, alto: Dp, forma: Shape -> Box(Modifier.size(ancho, alto).then(if (visible) Modifier.esqueleto(forma) else Modifier)) }
    Column(
        Modifier
            .verticalScroll(rememberScrollState(), enabled = false) // si no caben las cuatro, se recortan sin encogerse
            .then(if (visible) Modifier.testTag("esqueleto_versiones").semantics { contentDescription = descripcion } else Modifier),
    ) {
        repeat(4) {
            Row(
                Modifier.fillMaxWidth().height(72.dp).padding(start = RolaSpacing.xl, end = RolaSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(RolaSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                barra(20.dp, 20.dp, CircleShape)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(RolaSpacing.xs)) {
                    barra(140.dp, 14.dp, s.extraSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(RolaSpacing.xs), verticalAlignment = Alignment.CenterVertically) {
                        barra(72.dp, 12.dp, s.extraSmall)
                        barra(96.dp, 24.dp, s.small)
                    }
                }
                barra(32.dp, 14.dp, s.extraSmall)
            }
        }
    }
}

@Composable
private fun Version(r: LrclibResult, songDurationMs: Long, elegida: Boolean, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val igual = !needsChange(songDurationMs, r.durationS)
    val diff = durationDiff(songDurationMs, r.durationS)
    Row(
        Modifier
            .fillMaxWidth()
            .selectable(elegida, role = Role.RadioButton, onClick = onClick)
            .padding(start = RolaSpacing.md, end = RolaSpacing.lg, top = RolaSpacing.xxs, bottom = RolaSpacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(RolaSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(elegida, null, Modifier.padding(RolaSpacing.xs), colors = RadioButtonDefaults.colors(selectedColor = RolaTheme.colors.accent))
        Column(Modifier.weight(1f).padding(vertical = RolaSpacing.xs), verticalArrangement = Arrangement.spacedBy(RolaSpacing.xxs)) {
            Text(
                r.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = c.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(RolaSpacing.xs), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    r.artist,
                    Modifier.weight(1f, fill = false),
                    style = MaterialTheme.typography.bodyMedium,
                    color = c.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                OutlineChip(stringResource(if (r.synced != null) R.string.letra_sincronizada else R.string.letra_solo_texto), c.onSurfaceVariant, c.outline)
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(r.durationS?.let { formatDuration((it * 1000).toLong()) } ?: "—", style = MaterialTheme.typography.time.copy(fontSize = 13.sp, lineHeight = 18.sp), color = c.onSurface)
            when {
                diff == null -> Unit
                igual -> Text(stringResource(R.string.version_igual), style = MaterialTheme.typography.timeSmall, color = c.primary)
                else -> Text("${if (diff > 0) "+" else "−"}${abs(diff)} s", style = MaterialTheme.typography.timeSmall, color = c.onSurfaceVariant)
            }
        }
    }
}
