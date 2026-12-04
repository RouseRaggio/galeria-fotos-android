package co.edu.iub.galeriaapp.di

import co.edu.iub.galeriaapp.data.remote.GaleriaApi
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    // 10.0.2.2 es la IP con la que el emulador de Android ve el "localhost" del computador.
    // Si usas un celular fisico, cambia esta IP por la IP del computador en la red Wi-Fi.
    private const val BASE_URL = "http://10.0.2.2:8091/"

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder().create()

    @Provides
    @Singleton
    fun provideRetrofit(gson: Gson): Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()

    @Provides
    @Singleton
    fun provideGaleriaApi(retrofit: Retrofit): GaleriaApi =
        retrofit.create(GaleriaApi::class.java)

}
