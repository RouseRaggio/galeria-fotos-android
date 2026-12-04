package co.edu.iub.galeriaapp.domain.usecase

import co.edu.iub.galeriaapp.domain.repository.GaleriaDispositivoRepository

class ListarFotosUseCase(private val repository: GaleriaDispositivoRepository) {
    suspend operator fun invoke() = repository.listarFotos()
}
