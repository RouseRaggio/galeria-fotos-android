package co.edu.iub.galeriaapp.data.mapper.response

import co.edu.iub.galeriaapp.data.remote.response.FotoInfoResponse
import co.edu.iub.galeriaapp.domain.model.FotoInfo

fun FotoInfoResponse.toDomain() = FotoInfo(
    id = id,
    descripcion = descripcion ?: "",
    ubicacion = ubicacion ?: "",
    favorito = favorito,
    marcador = marcador
)
