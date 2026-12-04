package co.edu.iub.galeriaapp.data.repository

import android.content.IntentSender
import co.edu.iub.galeriaapp.data.local.MediaStoreDataSource
import co.edu.iub.galeriaapp.domain.model.Foto
import co.edu.iub.galeriaapp.domain.repository.GaleriaDispositivoRepository
import javax.inject.Inject

class GaleriaDispositivoRepositoryImpl @Inject constructor(
    private val mediaStore: MediaStoreDataSource
) : GaleriaDispositivoRepository {

    override suspend fun listarFotos(): List<Foto> {
        return mediaStore.consultarFotos()
    }

    override suspend fun prepararEliminacion(uris: List<String>): IntentSender? {
        return mediaStore.prepararEliminacion(uris)
    }
}
