package co.edu.iub.galeriaapp.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

// Guarda en memoria las imágenes ya cargadas para no leer el archivo cada vez que se dibuja
private object CacheImagenes {
    private val maxKb = (Runtime.getRuntime().maxMemory() / 1024 / 8).toInt()

    val cache = object : LruCache<String, Bitmap>(maxKb) {
        override fun sizeOf(key: String, value: Bitmap) = value.byteCount / 1024
    }
}

/**
 * Muestra una foto del teléfono a partir de su content:// uri.
 * La imagen se carga en segundo plano (Dispatchers.IO) y reducida al tamaño que se necesita:
 * una miniatura no necesita leer la foto completa de 12 MP.
 */
@Composable
fun ImagenGaleria(
    uri: String,
    descripcion: String,
    tamanoMax: Int,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val clave = "$uri@$tamanoMax"

    val bitmap by produceState(initialValue = CacheImagenes.cache.get(clave), clave) {
        // Al cambiar de foto (clave nueva) se busca en la caché o se carga desde el archivo
        value = CacheImagenes.cache.get(clave)
            ?: withContext(Dispatchers.IO) { cargarBitmap(context, uri, tamanoMax) }
                ?.also { CacheImagenes.cache.put(clave, it) }
    }

    val imagen = bitmap
    if (imagen != null) {
        Image(
            bitmap = imagen.asImageBitmap(),
            contentDescription = descripcion,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        // Mientras carga (o si el archivo ya no existe) se muestra un recuadro gris
        Box(modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant))
    }
}

private fun cargarBitmap(context: Context, uri: String, tamanoMax: Int): Bitmap? {
    val direccion = Uri.parse(uri)
    return try {
        when {
            // Miniaturas: Android ya las tiene generadas, es lo más rápido
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && tamanoMax <= 512 ->
                context.contentResolver.loadThumbnail(direccion, Size(tamanoMax, tamanoMax), null)

            // Foto grande: ImageDecoder respeta la rotación de la cámara y reduce el tamaño
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.P ->
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, direccion)) { decoder, info, _ ->
                    val lado = max(info.size.width, info.size.height)
                    if (lado > tamanoMax) {
                        val escala = tamanoMax.toFloat() / lado
                        decoder.setTargetSize(
                            (info.size.width * escala).toInt().coerceAtLeast(1),
                            (info.size.height * escala).toInt().coerceAtLeast(1)
                        )
                    }
                }

            // Android 8: BitmapFactory con inSampleSize para leer la imagen reducida
            else -> {
                val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(direccion)?.use { BitmapFactory.decodeStream(it, null, limites) }
                var muestra = 1
                while (max(limites.outWidth, limites.outHeight) / (muestra * 2) >= tamanoMax) muestra *= 2
                val opciones = BitmapFactory.Options().apply { inSampleSize = muestra }
                context.contentResolver.openInputStream(direccion)?.use { BitmapFactory.decodeStream(it, null, opciones) }
            }
        }
    } catch (e: Exception) {
        null
    }
}
