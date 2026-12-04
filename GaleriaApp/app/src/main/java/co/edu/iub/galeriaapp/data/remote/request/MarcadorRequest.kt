package co.edu.iub.galeriaapp.data.remote.request

import com.google.gson.annotations.SerializedName

data class MarcadorRequest(
    @SerializedName("marcador") val marcador: Boolean
)
