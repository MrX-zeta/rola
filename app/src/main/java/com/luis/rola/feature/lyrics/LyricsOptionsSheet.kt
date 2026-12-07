package com.luis.rola.feature.lyrics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.luis.rola.R
import com.luis.rola.core.designsystem.RolaSpacing

/** Hoja «Buscar letra» (SCR-61, 38:1690 / 51:4894) sobre Reproduciendo: en el teléfono o en internet (FR-003). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LyricsOptionsSheet(lrclibEnabled: Boolean, onPhone: () -> Unit, onInternet: () -> Unit, onDismiss: () -> Unit) {
    val c = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismiss,
        Modifier.testTag("hoja_buscar_letra"),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = c.surface,
    ) {
        Column(Modifier.navigationBarsPadding().padding(bottom = RolaSpacing.xl), verticalArrangement = Arrangement.spacedBy(RolaSpacing.xxs)) {
            Text(
                stringResource(R.string.buscar_letra),
                style = MaterialTheme.typography.titleLarge,
                color = c.onSurface,
                modifier = Modifier.padding(horizontal = RolaSpacing.xl),
            )
            Text(
                stringResource(R.string.letra_aun_no),
                style = MaterialTheme.typography.bodyMedium,
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(start = RolaSpacing.xl, end = RolaSpacing.xl, bottom = RolaSpacing.xs),
            )
            Option(R.drawable.ic_folder, stringResource(R.string.en_el_telefono), stringResource(R.string.en_el_telefono_texto), null, onPhone)
            Option(
                R.drawable.ic_globe,
                stringResource(R.string.en_internet),
                stringResource(if (lrclibEnabled) R.string.en_internet_texto else R.string.en_internet_texto_apagado),
                if (lrclibEnabled) null else stringResource(R.string.apagado),
                onInternet,
            )
        }
    }
}

@Composable
private fun Option(icon: Int, title: String, text: String, chip: String?, onClick: () -> Unit) {
    val c = MaterialTheme.colorScheme
    Row(
        Modifier
            .padding(horizontal = RolaSpacing.md, vertical = RolaSpacing.xxs)
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium) // 20 dp (38:1748)
            .background(c.surfaceContainer)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = RolaSpacing.md, end = RolaSpacing.sm, top = 14.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(RolaSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp).background(c.primaryContainer, CircleShape), Alignment.Center) {
            Icon(painterResource(icon), null, tint = c.onPrimaryContainer)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(RolaSpacing.xs), verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold), color = c.onSurface)
                if (chip != null) {
                    Text(
                        chip,
                        Modifier.border(1.dp, c.outline, MaterialTheme.shapes.small).padding(horizontal = 10.dp, vertical = RolaSpacing.xxs),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = c.onSurfaceVariant,
                    )
                }
            }
            Text(text, style = MaterialTheme.typography.bodySmall, color = c.onSurfaceVariant)
        }
        Icon(painterResource(R.drawable.ic_chevron_forward), null, tint = c.onSurfaceVariant)
    }
}
