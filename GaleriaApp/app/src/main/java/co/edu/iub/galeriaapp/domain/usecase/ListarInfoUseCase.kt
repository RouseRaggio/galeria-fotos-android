package co.edu.iub.galeriaapp.domain.usecase

import co.edu.iub.galeriaapp.domain.repository.FotoInfoRepository

class ListarInfoUseCase(private val repository: FotoInfoRepository) {
    suspend operator fun invoke() = repository.listar()
}
