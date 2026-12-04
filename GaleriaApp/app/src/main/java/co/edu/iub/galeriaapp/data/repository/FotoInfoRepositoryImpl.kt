package co.edu.iub.galeriaapp.data.repository

import co.edu.iub.galeriaapp.data.mapper.request.toRequest
import co.edu.iub.galeriaapp.data.mapper.response.toDomain
import co.edu.iub.galeriaapp.data.remote.GaleriaApi
import co.edu.iub.galeriaapp.data.remote.request.FavoritoRequest
import co.edu.iub.galeriaapp.data.remote.request.MarcadorRequest
import co.edu.iub.galeriaapp.domain.model.FotoEdicion
import co.edu.iub.galeriaapp.domain.model.FotoInfo
import co.edu.iub.galeriaapp.domain.repository.FotoInfoRepository
import javax.inject.Inject

class FotoInfoRepositoryImpl @Inject constructor(
    private val api: GaleriaApi
) : FotoInfoRepository {

    override suspend fun listar(): List<FotoInfo> {
        return api.listarInfo().map {
            it.toDomain()
        }
    }

    override suspend fun obtener(id: Long): FotoInfo {
        return api.obtenerInfo(id).toDomain()
    }

    override suspend fun editar(id: Long, edicion: FotoEdicion): FotoInfo {
        return api.editarInfo(id, edicion.toRequest()).toDomain()
    }

    override suspend fun cambiarFavorito(id: Long, favorito: Boolean): FotoInfo {
        return api.cambiarFavorito(id, FavoritoRequest(favorito)).toDomain()
    }

    override suspend fun cambiarMarcador(id: Long, marcador: Boolean): FotoInfo {
        return api.cambiarMarcador(id, MarcadorRequest(marcador)).toDomain()
    }

    override suspend fun borrar(id: Long) {
        api.borrarInfo(id)
    }
}
