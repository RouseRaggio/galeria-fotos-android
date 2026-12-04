package co.edu.iub.galeriaapp.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Abre la hoja de compartir de Android (WhatsApp, correo, Bluetooth...) con una o varias fotos.
 * FLAG_GRANT_READ_URI_PERMISSION le da permiso temporal a la app elegida para leer solo esas fotos.
 */
fun compartirConSistema(context: Context, uris: List<String>) {
    if (uris.isEmpty()) return

    val intent = if (uris.size == 1) {
        Intent(Intent.ACTION_SEND).apply {
            putExtra(Intent.EXTRA_STREAM, Uri.parse(uris.first()))
        }
    } else {
        Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris.map { Uri.parse(it) }))
        }
    }
    intent.type = "image/*"
    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)

    context.startActivity(Intent.createChooser(intent, "Compartir foto"))
}
