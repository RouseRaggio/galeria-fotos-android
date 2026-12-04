package co.edu.iub.galeriaapp.ui.state

import co.edu.iub.galeriaapp.domain.model.Compartido
import co.edu.iub.galeriaapp.domain.model.Contacto

data class CompartirUiState(
    val cargandoContactos: Boolean = false,
    val errorContactos: String? = null,
    val contactos: List<Contacto> = emptyList(),
    val destinoSeleccionado: String? = null,
    val enviando: Boolean = false,
    val errorEnvio: String? = null,
    val compartido: Compartido? = null
) {
    companion object {
        // Aplicaciones genéricas de destino (se dibujan con un círculo de color y su inicial)
        val APLICACIONES = listOf("Mensajes", "Correo", "Chat", "Nube", "Notas")
    }
}
