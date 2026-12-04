package co.edu.iub.galeriaapp.domain.usecase

import co.edu.iub.galeriaapp.domain.repository.CompartirRepository

class ListarContactosUseCase(private val repository: CompartirRepository) {
    suspend operator fun invoke() = repository.listarContactos()
}
