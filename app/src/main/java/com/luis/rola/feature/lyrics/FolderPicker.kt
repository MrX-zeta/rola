package com.luis.rola.feature.lyrics

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

// Punto de partida del selector (DEC-10); si no existe, el sistema abre su raíz.
private val RUTA_SUGERIDA: Uri = DocumentsContract.buildDocumentUri("com.android.externalstorage.documents", "primary:SnapTube Audio")

/**
 * Selector de la carpeta de letras (FR-030): recuerda el permiso de lectura entre reinicios y entrega la URI del árbol.
 * Devuelve la función que lo abre.
 */
@Composable
fun rememberLyricsFolderPicker(onPicked: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null && context.persist(uri)) onPicked(uri.toString())
    }
    return { launcher.launch(RUTA_SUGERIDA) }
}

private fun Context.persist(uri: Uri) = runCatching {
    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
}.isSuccess
