package co.edu.iub.galeriaapp.data.remote

import co.edu.iub.galeriaapp.data.remote.request.CompartirRequest
import co.edu.iub.galeriaapp.data.remote.request.EdicionRequest
import co.edu.iub.galeriaapp.data.remote.request.FavoritoRequest
import co.edu.iub.galeriaapp.data.remote.request.MarcadorRequest
import co.edu.iub.galeriaapp.data.remote.response.CompartidoResponse
import co.edu.iub.galeriaapp.data.remote.response.ContactoResponse
import co.edu.iub.galeriaapp.data.remote.response.FotoInfoResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints del backend. {id} es el id de la foto en la galería del teléfono
interface GaleriaApi {

    @GET("photos")
    suspend fun listarInfo(): List<FotoInfoResponse>

    @GET("photos/{id}")
    suspend fun obtenerInfo(@Path("id") id: Long): FotoInfoResponse

    @PUT("photos/{id}")
    suspend fun editarInfo(
        @Path("id") id: Long,
        @Body edicion: EdicionRequest
    ): FotoInfoResponse

    @PUT("photos/{id}/favorite")
    suspend fun cambiarFavorito(
        @Path("id") id: Long,
        @Body favorito: FavoritoRequest
    ): FotoInfoResponse

    @PUT("photos/{id}/bookmark")
    suspend fun cambiarMarcador(
        @Path("id") id: Long,
        @Body marcador: MarcadorRequest
    ): FotoInfoResponse

    @DELETE("photos/{id}")
    suspend fun borrarInfo(@Path("id") id: Long)

    @GET("contacts")
    suspend fun listarContactos(): List<ContactoResponse>

    @POST("shares")
    suspend fun compartir(@Body compartir: CompartirRequest): CompartidoResponse
}
