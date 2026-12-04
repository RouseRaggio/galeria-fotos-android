package co.edu.iub.galeriaapp.domain.usecase

import co.edu.iub.galeriaapp.domain.repository.CompartirRepository

class CompartirFotoUseCase(private val repository: CompartirRepository) {
    suspend operator fun invoke(fotoId: Long, destino: String) = repository.compartir(fotoId, destino)
}
