package co.edu.iub.galeriaapp.data.remote.response

import com.google.gson.annotations.SerializedName

data class CompartidoResponse(
    @SerializedName("id")
    val id: Int,

    @SerializedName("fotoId")
    val fotoId: Long,

    @SerializedName("destino")
    val destino: String,

    @SerializedName("fecha")
    val fecha: String
)
