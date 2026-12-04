package co.edu.iub.galeriaapp.data.repository

import co.edu.iub.galeriaapp.data.mapper.response.toDomain
import co.edu.iub.galeriaapp.data.remote.GaleriaApi
import co.edu.iub.galeriaapp.data.remote.request.CompartirRequest
import co.edu.iub.galeriaapp.domain.model.Compartido
import co.edu.iub.galeriaapp.domain.model.Contacto
import co.edu.iub.galeriaapp.domain.repository.CompartirRepository
import javax.inject.Inject

class CompartirRepositoryImpl @Inject constructor(
    private val api: GaleriaApi
) : CompartirRepository {

    override suspend fun listarContactos(): List<Contacto> {
        return api.listarContactos().map {
            it.toDomain()
        }
    }

    override suspend fun compartir(fotoId: Long, destino: String): Compartido {
        return api.compartir(CompartirRequest(fotoId, destino)).toDomain()
    }
}
