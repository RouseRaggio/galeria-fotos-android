package co.edu.iub.galeriaapp.di

import co.edu.iub.galeriaapp.data.repository.CompartirRepositoryImpl
import co.edu.iub.galeriaapp.data.repository.FotoInfoRepositoryImpl
import co.edu.iub.galeriaapp.data.repository.GaleriaDispositivoRepositoryImpl
import co.edu.iub.galeriaapp.domain.repository.CompartirRepository
import co.edu.iub.galeriaapp.domain.repository.FotoInfoRepository
import co.edu.iub.galeriaapp.domain.repository.GaleriaDispositivoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindGaleriaDispositivoRepository(
        impl: GaleriaDispositivoRepositoryImpl
    ): GaleriaDispositivoRepository

    @Binds
    @Singleton
    abstract fun bindFotoInfoRepository(
        impl: FotoInfoRepositoryImpl
    ): FotoInfoRepository

    @Binds
    @Singleton
    abstract fun bindCompartirRepository(
        impl: CompartirRepositoryImpl
    ): CompartirRepository

}
