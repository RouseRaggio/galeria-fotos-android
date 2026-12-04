package co.edu.iub.galeriaapp.di

import co.edu.iub.galeriaapp.domain.repository.CompartirRepository
import co.edu.iub.galeriaapp.domain.repository.FotoInfoRepository
import co.edu.iub.galeriaapp.domain.repository.GaleriaDispositivoRepository
import co.edu.iub.galeriaapp.domain.usecase.BorrarInfoUseCase
import co.edu.iub.galeriaapp.domain.usecase.CambiarFavoritoUseCase
import co.edu.iub.galeriaapp.domain.usecase.CambiarMarcadorUseCase
import co.edu.iub.galeriaapp.domain.usecase.CompartirFotoUseCase
import co.edu.iub.galeriaapp.domain.usecase.EditarFotoUseCase
import co.edu.iub.galeriaapp.domain.usecase.ListarContactosUseCase
import co.edu.iub.galeriaapp.domain.usecase.ListarFotosUseCase
import co.edu.iub.galeriaapp.domain.usecase.ListarInfoUseCase
import co.edu.iub.galeriaapp.domain.usecase.ObtenerInfoUseCase
import co.edu.iub.galeriaapp.domain.usecase.PrepararEliminacionUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
class UseCaseModule {

    @Provides
    fun provideListarFotosUseCase(repository: GaleriaDispositivoRepository) =
        ListarFotosUseCase(repository)

    @Provides
    fun providePrepararEliminacionUseCase(repository: GaleriaDispositivoRepository) =
        PrepararEliminacionUseCase(repository)

    @Provides
    fun provideListarInfoUseCase(repository: FotoInfoRepository) =
        ListarInfoUseCase(repository)

    @Provides
    fun provideObtenerInfoUseCase(repository: FotoInfoRepository) =
        ObtenerInfoUseCase(repository)

    @Provides
    fun provideEditarFotoUseCase(repository: FotoInfoRepository) =
        EditarFotoUseCase(repository)

    @Provides
    fun provideCambiarFavoritoUseCase(repository: FotoInfoRepository) =
        CambiarFavoritoUseCase(repository)

    @Provides
    fun provideCambiarMarcadorUseCase(repository: FotoInfoRepository) =
        CambiarMarcadorUseCase(repository)

    @Provides
    fun provideBorrarInfoUseCase(repository: FotoInfoRepository) =
        BorrarInfoUseCase(repository)

    @Provides
    fun provideListarContactosUseCase(repository: CompartirRepository) =
        ListarContactosUseCase(repository)

    @Provides
    fun provideCompartirFotoUseCase(repository: CompartirRepository) =
        CompartirFotoUseCase(repository)

}
