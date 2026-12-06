package com.luis.rola.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.luis.rola.R
import com.luis.rola.core.designsystem.RolaSpacing
import com.luis.rola.core.designsystem.filaAnimada
import com.luis.rola.core.designsystem.RolaTheme
import com.luis.rola.core.designsystem.pill
import com.luis.rola.core.lyrics.SavedEntry
import com.luis.rola.feature.library.Cover

/** Tamaño en KB para mostrar: nunca 0 si hay algo guardado. */
fun kb(bytes: Long): Int = if (bytes <= 0) 0 else maxOf(1L, (bytes + 1023) / 1024).toInt()

/**
 * Letras descargadas (SCR-71, Figma 40:1971 / 51:5439): resumen con «Borrar todas», una fila por letra con su bote
 * (sin deslizar) y, sin letras, el estado vacío. Plano (DEC-27).
 */
@Composable
fun SavedLyricsScreen(
    entries: List<SavedEntry>,
    onBack: () -> Unit,
    onRemove: (SavedEntry) -> Unit,
    onRemoveAll: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val c = MaterialTheme.colorScheme
    var confirmar by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().statusBarsPadding().testTag("letras_descargadas")) {
        BarraConVolver(stringResource(R.string.letras_descargadas), onBack)
        if (entries.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(horizontal = RolaSpacing.xxl).padding(contentPadding).testTag("sin_letras"),
                verticalArrangement = Arrangement.spacedBy(RolaSpacing.xs, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.sin_letras_titulo), style = MaterialTheme.typography.headlineSmall, color = c.onSurface, textAlign = TextAlign.Center)
                Text(stringResource(R.string.sin_letras_texto), style = MaterialTheme.typography.bodyLarge, color = c.onSurfaceVariant, textAlign = TextAlign.Center)
            }
            return@Column
        }
        Row(
            Modifier
                .padding(horizontal = RolaSpacing.md)
                .padding(bottom = RolaSpacing.xs)
                .fillMaxWidth()
                .background(c.surfaceContainer, MaterialTheme.shapes.medium)
                .padding(start = 20.dp, end = RolaSpacing.xs, top = RolaSpacing.sm, bottom = RolaSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(RolaSpacing.sm),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    pluralStringResource(R.plurals.n_letras, entries.size, entries.size),
                    style = MaterialTheme.typography.titleMedium,
                    color = c.onSurface,
                )
                Text(
                    stringResource(R.string.en_tu_telefono, kb(entries.sumOf { it.bytes })),
                    style = MaterialTheme.typography.bodySmall,
                    color = c.onSurfaceVariant,
                )
            }
            TextButton({ confirmar = true }, Modifier.heightIn(min = 48.dp).testTag("borrar_todas")) {
                Text(stringResource(R.string.borrar_todas), style = MaterialTheme.typography.labelLarge, color = c.primary)
            }
        }
        LazyColumn(Modifier.testTag("lista_letras"), contentPadding = PaddingValues(top = RolaSpacing.xxs, bottom = contentPadding.calculateBottomPadding())) {
            items(entries, key = { it.song.id }) { e -> Fila(e, filaAnimada()) { onRemove(e) } }
        }
    }
    if (confirmar) {
        val boton = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
        AlertDialog(
            { confirmar = false },
            containerColor = c.surface,
            title = { Text(stringResource(R.string.borrar_todas_titulo), style = MaterialTheme.typography.headlineSmall) },
            text = { Text(stringResource(R.string.borrar_todas_texto), style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                Button(
                    { confirmar = false; onRemoveAll() },
                    Modifier.testTag("confirmar_borrar_todas"),
                    shape = MaterialTheme.shapes.pill,
                    colors = ButtonDefaults.buttonColors(RolaTheme.colors.accent, RolaTheme.colors.onAccent),
                ) { Text(stringResource(R.string.borrar), style = boton) }
            },
            dismissButton = { TextButton({ confirmar = false }) { Text(stringResource(R.string.cancelar), style = boton, color = c.onSurface) } },
        )
    }
}

@Composable
private fun Fila(e: SavedEntry, modifier: Modifier, onRemove: () -> Unit) {
    val c = MaterialTheme.colorScheme
    val tipo = stringResource(if (e.synced) R.string.letra_sincronizada else R.string.letra_solo_texto)
    Row(
        modifier.fillMaxWidth().padding(start = 20.dp, end = RolaSpacing.xs, top = RolaSpacing.xs, bottom = RolaSpacing.xs).testTag("fila_letra"),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Cover(e.song, Modifier.size(48.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                e.song.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = c.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                stringResource(R.string.letra_fila, e.song.artist ?: stringResource(R.string.artista_desconocido), tipo, kb(e.bytes)),
                style = MaterialTheme.typography.bodySmall,
                color = c.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onRemove, Modifier.size(48.dp)) {
            Icon(painterResource(R.drawable.ic_delete), stringResource(R.string.borrar_letra_de, e.song.title), tint = c.onSurfaceVariant)
        }
    }
}
