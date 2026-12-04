package co.edu.iub.galeriaapp.data.remote.response

import com.google.gson.annotations.SerializedName

data class FotoInfoResponse(
    @SerializedName("id")
    val id: Long,

    @SerializedName("descripcion")
    val descripcion: String?,

    @SerializedName("ubicacion")
    val ubicacion: String?,

    @SerializedName("favorito")
    val favorito: Boolean,

    @SerializedName("marcador")
    val marcador: Boolean
)
