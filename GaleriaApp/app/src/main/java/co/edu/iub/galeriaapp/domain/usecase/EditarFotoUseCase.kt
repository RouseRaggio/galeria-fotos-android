package co.edu.iub.galeriaapp.domain.usecase

import co.edu.iub.galeriaapp.domain.model.FotoEdicion
import co.edu.iub.galeriaapp.domain.repository.FotoInfoRepository

class EditarFotoUseCase(private val repository: FotoInfoRepository) {
    suspend operator fun invoke(id: Long, edicion: FotoEdicion) = repository.editar(id, edicion)
}
