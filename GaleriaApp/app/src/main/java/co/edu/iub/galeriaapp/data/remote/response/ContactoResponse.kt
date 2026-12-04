package co.edu.iub.galeriaapp.data.remote.response

import com.google.gson.annotations.SerializedName

data class ContactoResponse(
    @SerializedName("id")
    val id: Int,

    @SerializedName("nombre")
    val nombre: String,

    @SerializedName("detalle")
    val detalle: String?
)
