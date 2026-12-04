package co.edu.iub.galeriaapp.data.remote.request

import com.google.gson.annotations.SerializedName

data class FavoritoRequest(
    @SerializedName("favorito") val favorito: Boolean
)
