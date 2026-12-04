package co.edu.iub.galeriaapp.data.local

import android.app.RecoverableSecurityException
import android.content.ContentUris
import android.content.Context
import android.content.IntentSender
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import co.edu.iub.galeriaapp.domain.model.Foto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import kotlin.math.round

/**
 * Lee y borra fotos de la galería del teléfono usando MediaStore (la base de datos de
 * archivos multimedia de Android). Requiere el permiso de lectura concedido por el usuario.
 */
class MediaStoreDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val formatoFecha = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)

    private fun coleccion(): Uri {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }
    }

    // Consulta todas las imágenes, de la más reciente a la más antigua.
    // Dispatchers.IO: la consulta se hace fuera del hilo principal para no congelar la pantalla.
    suspend fun consultarFotos(): List<Foto> = withContext(Dispatchers.IO) {
        val columnas = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
            MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.SIZE
        )
        val orden = "${MediaStore.Images.Media.DATE_ADDED} DESC"
        val fotos = mutableListOf<Foto>()

        context.contentResolver.query(coleccion(), columnas, null, null, orden)?.use { cursor ->
            val colId = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
            val colNombre = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            val colAlbum = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
            val colTomada = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
            val colAgregada = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
            val colAncho = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
            val colAlto = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
            val colTamano = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(colId)
                val ancho = cursor.getInt(colAncho)
                val alto = cursor.getInt(colAlto)
                // DATE_TAKEN viene en milisegundos; si no existe se usa DATE_ADDED (segundos)
                val tomada = cursor.getLong(colTomada)
                val milisegundos = if (tomada > 0) tomada else cursor.getLong(colAgregada) * 1000

                fotos.add(
                    Foto(
                        id = id,
                        uri = ContentUris.withAppendedId(coleccion(), id).toString(),
                        nombreArchivo = cursor.getString(colNombre) ?: "Imagen $id",
                        album = cursor.getString(colAlbum) ?: "Sin álbum",
                        fecha = formatoFecha.format(Date(milisegundos)),
                        ancho = ancho,
                        alto = alto,
                        megapixeles = round(ancho * alto / 100_000.0) / 10.0,
                        tamanoMb = round(cursor.getLong(colTamano) / 104_857.6) / 10.0
                    )
                )
            }
        }
        fotos
    }

    /**
     * Borrar fotos que no creó esta app exige que el usuario lo autorice:
     *  - Android 11+ (API 30): MediaStore.createDeleteRequest muestra el diálogo del sistema.
     *  - Android 10 (API 29): el borrado lanza RecoverableSecurityException con su propia solicitud.
     *  - Android 8 y 9: basta con el permiso WRITE_EXTERNAL_STORAGE, se borra directamente.
     */
    suspend fun prepararEliminacion(uris: List<String>): IntentSender? = withContext(Dispatchers.IO) {
        val lista = uris.map { Uri.parse(it) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            MediaStore.createDeleteRequest(context.contentResolver, lista).intentSender
        } else {
            var solicitud: IntentSender? = null
            for (uri in lista) {
                try {
                    context.contentResolver.delete(uri, null, null)
                } catch (e: SecurityException) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && e is RecoverableSecurityException) {
                        solicitud = e.userAction.actionIntent.intentSender
                        break
                    } else {
                        throw e
                    }
                }
            }
            solicitud
        }
    }
}
