package co.edu.iub.galeriaapp.domain.usecase

import co.edu.iub.galeriaapp.domain.repository.FotoInfoRepository

class CambiarMarcadorUseCase(private val repository: FotoInfoRepository) {
    suspend operator fun invoke(id: Long, marcador: Boolean) = repository.cambiarMarcador(id, marcador)
}
