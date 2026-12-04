package co.edu.iub.galeriaapp.domain.usecase

import co.edu.iub.galeriaapp.domain.repository.FotoInfoRepository

class BorrarInfoUseCase(private val repository: FotoInfoRepository) {
    suspend operator fun invoke(id: Long) = repository.borrar(id)
}
