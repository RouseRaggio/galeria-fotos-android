package co.edu.iub.galeriaapp.data.mapper.response

import co.edu.iub.galeriaapp.data.remote.response.CompartidoResponse
import co.edu.iub.galeriaapp.data.remote.response.ContactoResponse
import co.edu.iub.galeriaapp.domain.model.Compartido
import co.edu.iub.galeriaapp.domain.model.Contacto

fun ContactoResponse.toDomain() = Contacto(
    id = id,
    nombre = nombre,
    detalle = detalle ?: ""
)

fun CompartidoResponse.toDomain() = Compartido(
    id = id,
    fotoId = fotoId,
    destino = destino,
    fecha = fecha
)
