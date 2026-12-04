package co.edu.iub.galeriaapp.ui.permisos

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

// Nivel de acceso que el usuario le dio a la app sobre sus fotos
enum class AccesoGaleria {
    TOTAL,      // puede ver todas las fotos
    PARCIAL,    // Android 14+: solo las fotos que el usuario eligió
    NINGUNO     // todavía no concede el permiso o lo negó
}

// Permisos que se piden según la versión de Android del teléfono
fun permisosGaleria(): Array<String> {
    return when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE -> arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES,
            Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
        )
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> arrayOf(
            Manifest.permission.READ_MEDIA_IMAGES
        )
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE
        )
        else -> arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
    }
}

// Revisa qué permisos están concedidos en este momento
fun accesoGaleria(context: Context): AccesoGaleria {
    fun concedido(permiso: String) =
        ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED

    return when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> when {
            concedido(Manifest.permission.READ_MEDIA_IMAGES) -> AccesoGaleria.TOTAL
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
                    concedido(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) -> AccesoGaleria.PARCIAL
            else -> AccesoGaleria.NINGUNO
        }
        concedido(Manifest.permission.READ_EXTERNAL_STORAGE) -> AccesoGaleria.TOTAL
        else -> AccesoGaleria.NINGUNO
    }
}
