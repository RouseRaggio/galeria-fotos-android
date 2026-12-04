package co.edu.iub.galeriaapp.data.mapper.request

import co.edu.iub.galeriaapp.data.remote.request.EdicionRequest
import co.edu.iub.galeriaapp.domain.model.FotoEdicion

fun FotoEdicion.toRequest() = EdicionRequest(
    descripcion = descripcion.trim(),
    ubicacion = ubicacion.trim()
)
