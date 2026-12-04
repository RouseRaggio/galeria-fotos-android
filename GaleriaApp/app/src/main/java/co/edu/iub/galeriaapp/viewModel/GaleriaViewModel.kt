package co.edu.iub.galeriaapp.viewModel

import android.content.IntentSender
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.edu.iub.galeriaapp.domain.model.Foto
import co.edu.iub.galeriaapp.domain.model.FotoEdicion
import co.edu.iub.galeriaapp.domain.model.FotoInfo
import co.edu.iub.galeriaapp.domain.usecase.BorrarInfoUseCase
import co.edu.iub.galeriaapp.domain.usecase.CambiarFavoritoUseCase
import co.edu.iub.galeriaapp.domain.usecase.CambiarMarcadorUseCase
import co.edu.iub.galeriaapp.domain.usecase.EditarFotoUseCase
import co.edu.iub.galeriaapp.domain.usecase.ListarFotosUseCase
import co.edu.iub.galeriaapp.domain.usecase.ListarInfoUseCase
import co.edu.iub.galeriaapp.domain.usecase.ObtenerInfoUseCase
import co.edu.iub.galeriaapp.domain.usecase.PrepararEliminacionUseCase
import co.edu.iub.galeriaapp.ui.permisos.AccesoGaleria
import co.edu.iub.galeriaapp.ui.state.GaleriaUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GaleriaViewModel @Inject constructor(
    private val listarFotosUseCase: ListarFotosUseCase,
    private val prepararEliminacionUseCase: PrepararEliminacionUseCase,
    private val listarInfoUseCase: ListarInfoUseCase,
    private val obtenerInfoUseCase: ObtenerInfoUseCase,
    private val editarFotoUseCase: EditarFotoUseCase,
    private val cambiarFavoritoUseCase: CambiarFavoritoUseCase,
    private val cambiarMarcadorUseCase: CambiarMarcadorUseCase,
    private val borrarInfoUseCase: BorrarInfoUseCase
) : ViewModel() {

    var uiState by mutableStateOf(GaleriaUiState())
        private set

    // ---------------- Permisos ----------------

    // Se llama cada vez que la app vuelve al primer plano (por ejemplo, al regresar de Ajustes)
    fun revisarPermiso(acceso: AccesoGaleria) {
        val antes = uiState.acceso
        uiState = uiState.copy(acceso = acceso)
        if (acceso == AccesoGaleria.NINGUNO) {
            // Si llega acá sin haber negado (p. ej. revocado desde Ajustes) se puede volver a pedir
            uiState = uiState.copy(fotos = emptyList(), fotosFiltradas = emptyList())
            return
        }
        uiState = uiState.copy(permisoBloqueado = false)
        negaciones = 0
        // Primera carga con spinner; las siguientes se hacen en silencio para tomar fotos nuevas o borradas
        cargarFotos(silencioso = antes != AccesoGaleria.NINGUNO && uiState.fotos.isNotEmpty())
    }

    private var negaciones = 0

    // Respuesta del diálogo de permisos. sinExplicacion = Android ya no mostraría la explicación.
    // Cerrar el diálogo una vez también da sinExplicacion, por eso se exige que haya negado 2 veces
    fun resultadoPermiso(acceso: AccesoGaleria, sinExplicacion: Boolean) {
        if (acceso == AccesoGaleria.NINGUNO) negaciones++
        uiState = uiState.copy(
            permisoBloqueado = acceso == AccesoGaleria.NINGUNO && sinExplicacion && negaciones >= 2
        )
        revisarPermiso(acceso)
    }

    // ---------------- Pantalla Fotos ----------------

    // Lee la galería del teléfono (MediaStore) y luego la información extra del backend (GET /photos)
    fun cargarFotos(silencioso: Boolean = false) {
        if (!silencioso) uiState = uiState.copy(cargando = true, error = null)
        viewModelScope.launch {
            try {
                val fotos = listarFotosUseCase()
                actualizarLista(fotos)
                uiState = uiState.copy(cargando = false, error = null)
            } catch (e: Exception) {
                uiState = uiState.copy(cargando = false, error = "No se pudo leer la galería del teléfono.")
                return@launch
            }
            cargarInfo()
        }
    }

    fun cargarInfo() {
        viewModelScope.launch {
            try {
                val infos = listarInfoUseCase().associateBy { it.id }
                uiState = uiState.copy(infos = infos, avisoServidor = null)
                actualizarLista(uiState.fotos)
            } catch (e: Exception) {
                uiState = uiState.copy(
                    avisoServidor = "Sin conexión con el servidor: no se muestran descripciones ni favoritos."
                )
                mensajeError(e) // registra el detalle en Logcat
            }
        }
    }

    fun mostrarBusqueda() {
        val visible = !uiState.buscando
        uiState = uiState.copy(buscando = visible)
        // Al cerrar la barra de búsqueda se limpia el filtro
        if (!visible) cambiarBusqueda("")
    }

    fun cambiarBusqueda(texto: String) {
        uiState = uiState.copy(
            busqueda = texto,
            fotosFiltradas = filtrar(uiState.fotos, texto)
        )
    }

    fun cambiarModoSeleccion() {
        uiState = uiState.copy(
            modoSeleccion = !uiState.modoSeleccion,
            seleccionadas = emptySet()
        )
    }

    fun alternarSeleccion(id: Long) {
        val seleccionadas = if (id in uiState.seleccionadas) {
            uiState.seleccionadas - id
        } else {
            uiState.seleccionadas + id
        }
        uiState = uiState.copy(seleccionadas = seleccionadas)
    }

    fun urisSeleccionadas(): List<String> {
        return uiState.fotos.filter { it.id in uiState.seleccionadas }.map { it.uri }
    }

    fun limpiarMensaje() {
        uiState = uiState.copy(mensaje = null)
    }

    // ---------------- Eliminar archivos del teléfono ----------------

    /**
     * Paso 1: pide a Android eliminar los archivos. Si Android exige la autorización del usuario
     * se llama onNecesitaAutorizacion con la solicitud para que la pantalla muestre el diálogo.
     * Si no hace falta (Android 8 y 9), los archivos ya quedaron borrados.
     */
    fun eliminar(ids: List<Long>, onNecesitaAutorizacion: (IntentSender) -> Unit) {
        val uris = uiState.fotos.filter { it.id in ids }.map { it.uri }
        if (uris.isEmpty()) return
        uiState = uiState.copy(eliminando = true, pendientesEliminar = ids, mensaje = null)
        viewModelScope.launch {
            try {
                val solicitud = prepararEliminacionUseCase(uris)
                if (solicitud != null) {
                    onNecesitaAutorizacion(solicitud)
                } else {
                    confirmarEliminacion(true)
                }
            } catch (e: Exception) {
                uiState = uiState.copy(
                    eliminando = false,
                    pendientesEliminar = emptyList(),
                    mensaje = "No se pudo eliminar: la app no tiene permiso sobre ese archivo."
                )
            }
        }
    }

    // Paso 2: resultado del diálogo del sistema (aceptado = el usuario tocó "Permitir")
    fun confirmarEliminacion(aceptado: Boolean) {
        val ids = uiState.pendientesEliminar
        if (!aceptado) {
            uiState = uiState.copy(eliminando = false, pendientesEliminar = emptyList(), mensaje = "No se eliminó nada")
            return
        }
        // Si se borró la foto abierta en el detalle, se pasa a la que quedó en su lugar (o null si no quedan)
        val detalle = uiState.fotoDetalle
        val posicion = if (detalle != null) uiState.fotos.indexOfFirst { it.id == detalle.id } else -1
        val restantes = uiState.fotos.filter { it.id !in ids }
        actualizarLista(restantes)
        val nuevoDetalle = if (detalle != null && detalle.id in ids) {
            restantes.getOrNull(posicion) ?: restantes.lastOrNull()
        } else {
            uiState.fotoDetalle
        }
        uiState = uiState.copy(
            fotoDetalle = nuevoDetalle,
            eliminando = false,
            pendientesEliminar = emptyList(),
            modoSeleccion = false,
            seleccionadas = emptySet(),
            mensaje = if (ids.size == 1) "Se eliminó 1 foto" else "Se eliminaron ${ids.size} fotos"
        )
        // DELETE /photos/{id}: se borra también la información extra del backend.
        // Si el servidor no responde no pasa nada grave: la foto ya no existe en el teléfono.
        viewModelScope.launch {
            for (id in ids) {
                try {
                    borrarInfoUseCase(id)
                } catch (e: Exception) {
                    mensajeError(e)
                }
            }
        }
    }

    // ---------------- Pantalla Detalle ----------------

    // La foto se toma de la lista local y su información extra se consulta con GET /photos/{id}
    fun cargarDetalle(id: Long) {
        uiState = uiState.copy(cargandoDetalle = true, fotoDetalle = buscarFoto(id))
        viewModelScope.launch {
            try {
                val info = obtenerInfoUseCase(id)
                guardarInfo(info)
                uiState = uiState.copy(cargandoDetalle = false, avisoServidor = null)
            } catch (e: Exception) {
                uiState = uiState.copy(cargandoDetalle = false, avisoServidor = mensajeError(e))
            }
        }
    }

    fun alternarInfo() {
        uiState = uiState.copy(mostrarInfo = !uiState.mostrarInfo)
    }

    // PUT /photos/{id}/favorite
    fun cambiarFavorito() {
        val foto = uiState.fotoDetalle ?: return
        uiState = uiState.copy(procesando = true, mensaje = null)
        viewModelScope.launch {
            try {
                val info = cambiarFavoritoUseCase(foto.id, !foto.favorito)
                guardarInfo(info)
                uiState = uiState.copy(
                    procesando = false,
                    mensaje = if (info.favorito) "Agregada a favoritos" else "Quitada de favoritos"
                )
            } catch (e: Exception) {
                uiState = uiState.copy(procesando = false, mensaje = mensajeError(e))
            }
        }
    }

    // PUT /photos/{id}/bookmark
    fun cambiarMarcador() {
        val foto = uiState.fotoDetalle ?: return
        uiState = uiState.copy(procesando = true, mensaje = null)
        viewModelScope.launch {
            try {
                val info = cambiarMarcadorUseCase(foto.id, !foto.marcador)
                guardarInfo(info)
                uiState = uiState.copy(
                    procesando = false,
                    mensaje = if (info.marcador) "Marcador agregado" else "Marcador quitado"
                )
            } catch (e: Exception) {
                uiState = uiState.copy(procesando = false, mensaje = mensajeError(e))
            }
        }
    }

    fun agregarPantallaInicio() {
        uiState = uiState.copy(mensaje = "Los accesos directos no están disponibles en este prototipo")
    }

    fun buscarFoto(id: Long): Foto? {
        return uiState.fotos.find { it.id == id }
    }

    // ---------------- Pantalla Editar ----------------

    fun iniciarEdicion() {
        val foto = uiState.fotoDetalle ?: return
        uiState = uiState.copy(
            descripcionEditada = foto.descripcion,
            ubicacionEditada = foto.ubicacion,
            errorDescripcion = null,
            errorUbicacion = null,
            errorGuardar = null
        )
    }

    fun cambiarDescripcion(texto: String) {
        uiState = uiState.copy(descripcionEditada = texto, errorDescripcion = null)
    }

    fun cambiarUbicacion(texto: String) {
        uiState = uiState.copy(ubicacionEditada = texto, errorUbicacion = null)
    }

    // PUT /photos/{id}. Solo navega (onGuardado) si el servidor confirma el cambio
    fun guardarEdicion(onGuardado: () -> Unit) {
        val foto = uiState.fotoDetalle ?: return
        if (!validarEdicion()) return

        uiState = uiState.copy(guardando = true, errorGuardar = null)
        viewModelScope.launch {
            try {
                val info = editarFotoUseCase(
                    foto.id,
                    FotoEdicion(uiState.descripcionEditada, uiState.ubicacionEditada)
                )
                guardarInfo(info)
                uiState = uiState.copy(guardando = false, mensaje = "Información actualizada")
                onGuardado()
            } catch (e: Exception) {
                uiState = uiState.copy(guardando = false, errorGuardar = mensajeError(e))
            }
        }
    }

    // Las mismas reglas que valida el backend
    private fun validarEdicion(): Boolean {
        val descripcion = uiState.descripcionEditada.trim()
        val ubicacion = uiState.ubicacionEditada.trim()

        val errorDescripcion = if (descripcion.length > GaleriaUiState.MAX_DESCRIPCION) {
            "Máximo ${GaleriaUiState.MAX_DESCRIPCION} caracteres"
        } else null

        val errorUbicacion = when {
            ubicacion.length > GaleriaUiState.MAX_UBICACION ->
                "Máximo ${GaleriaUiState.MAX_UBICACION} caracteres"
            ubicacion.isNotEmpty() && ubicacion.length < 3 -> "Escribe al menos 3 caracteres"
            ubicacion.count { it.isDigit() } >= 7 ->
                "No escribas direcciones exactas ni números de teléfono"
            else -> null
        }

        uiState = uiState.copy(errorDescripcion = errorDescripcion, errorUbicacion = errorUbicacion)
        return errorDescripcion == null && errorUbicacion == null
    }

    // ---------------- Funciones de apoyo ----------------

    // Une cada foto del teléfono con su información del backend (si tiene)
    private fun actualizarLista(fotos: List<Foto>) {
        val unidas = fotos.map { foto ->
            val info = uiState.infos[foto.id]
            if (info == null) foto.copy(descripcion = "", ubicacion = "", favorito = false, marcador = false)
            else foto.copy(
                descripcion = info.descripcion,
                ubicacion = info.ubicacion,
                favorito = info.favorito,
                marcador = info.marcador
            )
        }
        uiState = uiState.copy(
            fotos = unidas,
            fotosFiltradas = filtrar(unidas, uiState.busqueda),
            fotoDetalle = uiState.fotoDetalle?.let { detalle -> unidas.find { it.id == detalle.id } ?: detalle }
        )
    }

    private fun guardarInfo(info: FotoInfo) {
        uiState = uiState.copy(infos = uiState.infos + (info.id to info))
        actualizarLista(uiState.fotos)
    }

    // Búsqueda por nombre de archivo, álbum, descripción o ubicación
    private fun filtrar(fotos: List<Foto>, texto: String): List<Foto> {
        val filtro = texto.trim()
        if (filtro.isEmpty()) return fotos
        return fotos.filter { foto ->
            foto.nombreArchivo.contains(filtro, ignoreCase = true) ||
                    foto.album.contains(filtro, ignoreCase = true) ||
                    foto.descripcion.contains(filtro, ignoreCase = true) ||
                    foto.ubicacion.contains(filtro, ignoreCase = true)
        }
    }
}
