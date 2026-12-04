package co.edu.iub.galeriaapp.ui.state

import co.edu.iub.galeriaapp.domain.model.Foto
import co.edu.iub.galeriaapp.domain.model.FotoInfo
import co.edu.iub.galeriaapp.ui.permisos.AccesoGaleria

data class GaleriaUiState(
    // Permiso de lectura de la galería
    val acceso: AccesoGaleria = AccesoGaleria.NINGUNO,
    val permisoBloqueado: Boolean = false,   // el usuario negó el permiso y marcó "no volver a preguntar"

    // Pantalla Fotos (cuadrícula)
    val cargando: Boolean = false,
    val error: String? = null,
    val fotos: List<Foto> = emptyList(),
    val fotosFiltradas: List<Foto> = emptyList(),
    val infos: Map<Long, FotoInfo> = emptyMap(),
    val avisoServidor: String? = null,       // el backend no respondió: se ven las fotos pero sin info extra
    val buscando: Boolean = false,
    val busqueda: String = "",
    val modoSeleccion: Boolean = false,
    val seleccionadas: Set<Long> = emptySet(),

    // Pantalla Detalle
    val cargandoDetalle: Boolean = false,
    val fotoDetalle: Foto? = null,
    val mostrarInfo: Boolean = false,
    val procesando: Boolean = false,

    // Eliminación: ids que esperan la autorización del usuario en el diálogo del sistema
    val pendientesEliminar: List<Long> = emptyList(),
    val eliminando: Boolean = false,

    // Pantalla Editar (formulario con validación)
    val descripcionEditada: String = "",
    val ubicacionEditada: String = "",
    val errorDescripcion: String? = null,
    val errorUbicacion: String? = null,
    val guardando: Boolean = false,
    val errorGuardar: String? = null,

    // Mensaje corto para el usuario (acción realizada o error de una acción)
    val mensaje: String? = null
) {
    companion object {
        const val MAX_DESCRIPCION = 150
        const val MAX_UBICACION = 60
    }
}
