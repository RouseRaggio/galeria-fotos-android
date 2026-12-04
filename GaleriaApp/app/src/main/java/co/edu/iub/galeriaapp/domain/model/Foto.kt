package co.edu.iub.galeriaapp.domain.model

// Foto de la galería del teléfono + la información extra que guarda el backend
data class Foto(
    val id: Long,              // id de la foto en MediaStore
    val uri: String,           // content://media/... (dirección del archivo en el teléfono)
    val nombreArchivo: String,
    val album: String,
    val fecha: String,         // yyyy-MM-dd HH:mm
    val ancho: Int,
    val alto: Int,
    val megapixeles: Double,
    val tamanoMb: Double,
    val descripcion: String = "",
    val ubicacion: String = "",
    val favorito: Boolean = false,
    val marcador: Boolean = false
)
