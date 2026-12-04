package co.edu.iub.galeriaapp.data.remote.request

import com.google.gson.annotations.SerializedName

data class CompartirRequest(
    @SerializedName("fotoId") val fotoId: Long,
    @SerializedName("destino") val destino: String
)
