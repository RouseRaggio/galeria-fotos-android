package co.edu.iub.galeriaapp.domain.usecase

import co.edu.iub.galeriaapp.domain.repository.GaleriaDispositivoRepository

class PrepararEliminacionUseCase(private val repository: GaleriaDispositivoRepository) {
    suspend operator fun invoke(uris: List<String>) = repository.prepararEliminacion(uris)
}
