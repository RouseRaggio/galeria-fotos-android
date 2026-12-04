package co.edu.iub.galeriaapp.domain.usecase

import co.edu.iub.galeriaapp.domain.repository.FotoInfoRepository

class CambiarFavoritoUseCase(private val repository: FotoInfoRepository) {
    suspend operator fun invoke(id: Long, favorito: Boolean) = repository.cambiarFavorito(id, favorito)
}
