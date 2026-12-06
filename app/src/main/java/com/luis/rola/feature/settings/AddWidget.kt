package com.luis.rola.feature.settings

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.luis.rola.R
import com.luis.rola.core.designsystem.RolaSpacing
import com.luis.rola.core.designsystem.RolaTheme
import com.luis.rola.feature.widget.RolaWidgetReceiver

/** Qué hace «Agregar widget» (DEC-14, aclaraciones 2 y 3). */
enum class AddWidgetAction { ALREADY, STEPS, PIN }

fun addWidgetAction(hasWidget: Boolean, pinSupported: Boolean) = when {
    hasWidget -> AddWidgetAction.ALREADY
    pinSupported -> AddWidgetAction.PIN
    else -> AddWidgetAction.STEPS
}

private fun Context.widgetProvider() = ComponentName(this, RolaWidgetReceiver::class.java)

fun Context.hasRolaWidget() = AppWidgetManager.getInstance(this).getAppWidgetIds(widgetProvider()).isNotEmpty()

fun Context.canPinWidget() = AppWidgetManager.getInstance(this).isRequestPinAppWidgetSupported

/** `false` si el inicio rechazó la petición. Que la acepte no garantiza que muestre algo (HyperOS). */
fun Context.requestRolaWidget() = AppWidgetManager.getInstance(this).requestPinAppWidget(widgetProvider(), null, null)

/** Pasos para agregarlo a mano: el inicio no lo admite desde la app o no respondió (FR-043). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetStepsSheet(onDismiss: () -> Unit) {
    val c = MaterialTheme.colorScheme
    ModalBottomSheet(
        onDismiss,
        Modifier.testTag("hoja_pasos_widget"),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = c.surface,
    ) {
        Column(
            Modifier.navigationBarsPadding().padding(start = RolaSpacing.xl, end = RolaSpacing.xl, bottom = RolaSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(RolaSpacing.sm),
        ) {
            Text(stringResource(R.string.agregar_widget), style = MaterialTheme.typography.titleLarge, color = c.onSurface)
            listOf(R.string.widget_paso_1, R.string.widget_paso_2, R.string.widget_paso_3).forEachIndexed { i, paso ->
                Row(horizontalArrangement = Arrangement.spacedBy(RolaSpacing.sm)) {
                    Text("${i + 1}", Modifier.widthIn(min = RolaSpacing.md), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = c.onSurface)
                    Text(stringResource(paso), style = MaterialTheme.typography.bodyLarge, color = c.onSurfaceVariant)
                }
            }
            Button(
                onDismiss,
                Modifier.fillMaxWidth().padding(top = RolaSpacing.xs),
                colors = ButtonDefaults.buttonColors(containerColor = RolaTheme.colors.accent, contentColor = RolaTheme.colors.onAccent),
            ) { Text(stringResource(R.string.entendido)) }
        }
    }
}
