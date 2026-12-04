package co.edu.iub.galeriaapp.data.remote.request

import com.google.gson.annotations.SerializedName

data class EdicionRequest(
    @SerializedName("descripcion") val descripcion: String,
    @SerializedName("ubicacion") val ubicacion: String
)
