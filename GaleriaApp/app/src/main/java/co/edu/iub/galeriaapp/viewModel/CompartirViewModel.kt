package co.edu.iub.galeriaapp.viewModel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.galeriaapp.domain.usecase.CompartirFotoUseCase
import co.edu.iub.galeriaapp.domain.usecase.ListarContactosUseCase
import co.edu.iub.galeriaapp.ui.state.CompartirUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CompartirViewModel @Inject constructor(
    private val listarContactosUseCase: ListarContactosUseCase,
    private val compartirFotoUseCase: CompartirFotoUseCase
) : ViewModel() {

    var uiState by mutableStateOf(CompartirUiState())
        private set

    // Se llama cada vez que se abre la hoja de compartir: limpia la selección anterior
    fun iniciar() {
        uiState = CompartirUiState(contactos = uiState.contactos)
        cargarContactos()
    }

    // GET /contacts
    fun cargarContactos() {
        uiState = uiState.copy(cargandoContactos = true, errorContactos = null)
        viewModelScope.launch {
            try {
                val contactos = listarContactosUseCase()
                uiState = uiState.copy(cargandoContactos = false, contactos = contactos)
            } catch (e: Exception) {
                uiState = uiState.copy(cargandoContactos = false, errorContactos = mensajeError(e))
            }
        }
    }

    fun seleccionarDestino(destino: String) {
        // Tocar de nuevo el mismo destino lo deselecciona
        val nuevo = if (uiState.destinoSeleccionado == destino) null else destino
        uiState = uiState.copy(destinoSeleccionado = nuevo, errorEnvio = null)
    }

    // POST /shares: registra el envío en el backend y luego (onRegistrado) se abre la hoja de Android
    fun compartir(fotoId: Long, onRegistrado: () -> Unit) {
        val destino = uiState.destinoSeleccionado
        if (destino == null) {
            uiState = uiState.copy(errorEnvio = "Elige un contacto o una aplicación")
            return
        }
        uiState = uiState.copy(enviando = true, errorEnvio = null)
        viewModelScope.launch {
            try {
                val compartido = compartirFotoUseCase(fotoId, destino)
                uiState = uiState.copy(enviando = false, compartido = compartido)
                onRegistrado()
            } catch (e: Exception) {
                uiState = uiState.copy(enviando = false, errorEnvio = mensajeError(e))
            }
        }
    }
}
