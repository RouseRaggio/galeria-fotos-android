package co.edu.iub.galeriaapp.domain.repository

import co.edu.iub.galeriaapp.domain.model.FotoEdicion
import co.edu.iub.galeriaapp.domain.model.FotoInfo

// Información extra de las fotos guardada en el backend
interface FotoInfoRepository {
    suspend fun listar(): List<FotoInfo>
    suspend fun obtener(id: Long): FotoInfo
    suspend fun editar(id: Long, edicion: FotoEdicion): FotoInfo
    suspend fun cambiarFavorito(id: Long, favorito: Boolean): FotoInfo
    suspend fun cambiarMarcador(id: Long, marcador: Boolean): FotoInfo
    suspend fun borrar(id: Long)
}
