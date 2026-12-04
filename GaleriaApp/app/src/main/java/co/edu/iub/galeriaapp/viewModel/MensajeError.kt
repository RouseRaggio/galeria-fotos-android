package co.edu.iub.galeriaapp.viewModel

import android.util.Log
import retrofit2.HttpException
import java.io.IOException

// Convierte una excepción de red en un mensaje entendible para el usuario
fun mensajeError(e: Exception): String {
    // Se registra el detalle técnico en Logcat para depurar
    Log.e("GaleriaApp", "Error al comunicarse con el backend", e)

    return when (e) {
        is IOException -> "No hay conexión con el servidor. Verifica que el backend esté encendido."
        is HttpException -> when (e.code()) {
            400 -> "El servidor rechazó los datos enviados. Revisa los datos."
            404 -> "La foto ya no existe en el servidor."
            else -> "El servidor respondió con un error (${e.code()})."
        }
        else -> "Ocurrió un error inesperado. Intenta de nuevo."
    }
}
