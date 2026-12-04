package co.edu.iub.galeriaapp.domain.model

// Información que el teléfono no guarda y que se almacena en el backend
data class FotoInfo(
    val id: Long,
    val descripcion: String,
    val ubicacion: String,
    val favorito: Boolean,
    val marcador: Boolean
)
