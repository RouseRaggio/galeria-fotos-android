package co.edu.iub.galeriaapp.domain.repository

import android.content.IntentSender
import co.edu.iub.galeriaapp.domain.model.Foto

// Acceso a las fotos guardadas en el teléfono (MediaStore)
interface GaleriaDispositivoRepository {
    suspend fun listarFotos(): List<Foto>

    // Si Android necesita que el usuario autorice el borrado devuelve la solicitud del sistema;
    // si no hace falta autorización, borra los archivos y devuelve null
    suspend fun prepararEliminacion(uris: List<String>): IntentSender?
}
