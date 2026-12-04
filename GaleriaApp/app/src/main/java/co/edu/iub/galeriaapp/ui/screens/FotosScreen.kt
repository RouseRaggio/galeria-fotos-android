package co.edu.iub.galeriaapp.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import co.edu.iub.galeriaapp.R
import co.edu.iub.galeriaapp.ui.components.EstadoCargando
import co.edu.iub.galeriaapp.ui.components.EstadoError
import co.edu.iub.galeriaapp.ui.components.EstadoVacio
import co.edu.iub.galeriaapp.ui.components.FotoMiniatura
import co.edu.iub.galeriaapp.ui.components.MensajeAviso
import co.edu.iub.galeriaapp.ui.components.compartirConSistema
import co.edu.iub.galeriaapp.ui.components.soloFecha
import co.edu.iub.galeriaapp.ui.permisos.AccesoGaleria
import co.edu.iub.galeriaapp.ui.permisos.accesoGaleria
import co.edu.iub.galeriaapp.ui.permisos.permisosGaleria
import co.edu.iub.galeriaapp.viewModel.GaleriaViewModel

@Composable
fun FotosScreen(
    viewModel: GaleriaViewModel,
    onAbrirFoto: (Long) -> Unit
) {
    val state = viewModel.uiState
    val context = LocalContext.current
    val activity = LocalActivity.current
    var confirmarEliminar by remember { mutableStateOf(false) }

    // Diálogo del sistema para conceder el permiso de lectura
    val permisoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val acceso = accesoGaleria(context)
        // Si Android ya no muestra la explicación, el usuario marcó "no volver a preguntar"
        val sinExplicacion = activity != null &&
                !ActivityCompat.shouldShowRequestPermissionRationale(activity, permisosGaleria().first())
        viewModel.resultadoPermiso(acceso, sinExplicacion)
    }

    // Diálogo del sistema para autorizar el borrado de archivos
    val eliminarLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { resultado ->
        viewModel.confirmarEliminacion(resultado.resultCode == Activity.RESULT_OK)
    }

    fun eliminarSeleccionadas() {
        viewModel.eliminar(state.seleccionadas.toList()) { solicitud ->
            eliminarLauncher.launch(IntentSenderRequest.Builder(solicitud).build())
        }
    }

    Scaffold(
        bottomBar = {
            if (state.modoSeleccion && state.acceso != AccesoGaleria.NINGUNO) {
                BarraSeleccion(
                    cantidad = state.seleccionadas.size,
                    eliminando = state.eliminando,
                    confirmar = confirmarEliminar,
                    onCompartir = { compartirConSistema(context, viewModel.urisSeleccionadas()) },
                    onEliminar = {
                        // Desde Android 11 el propio sistema pide confirmación; antes se pide aquí
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R || confirmarEliminar) {
                            confirmarEliminar = false
                            eliminarSeleccionadas()
                        } else {
                            confirmarEliminar = true
                        }
                    },
                    onCancelarConfirmacion = { confirmarEliminar = false }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (state.acceso == AccesoGaleria.NINGUNO) {
                SinPermiso(
                    bloqueado = state.permisoBloqueado,
                    onPedirPermiso = { permisoLauncher.launch(permisosGaleria()) },
                    onAbrirAjustes = { abrirAjustes(context) }
                )
            } else {
                Encabezado(
                    total = state.fotosFiltradas.size,
                    fecha = state.fotos.firstOrNull()?.fecha,
                    modoSeleccion = state.modoSeleccion,
                    onBuscar = { viewModel.mostrarBusqueda() },
                    onSeleccionar = { viewModel.cambiarModoSeleccion() }
                )

                if (state.buscando) {
                    OutlinedTextField(
                        value = state.busqueda,
                        onValueChange = { viewModel.cambiarBusqueda(it) },
                        placeholder = { Text("Buscar por nombre, álbum o lugar") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                if (state.acceso == AccesoGaleria.PARCIAL) {
                    Aviso(
                        texto = "Solo ves las fotos que elegiste.",
                        boton = "Elegir más",
                        onClick = { permisoLauncher.launch(permisosGaleria()) }
                    )
                }

                state.avisoServidor?.let {
                    Aviso(texto = it, boton = "Reintentar", onClick = { viewModel.cargarInfo() })
                }

                state.mensaje?.let {
                    MensajeAviso(mensaje = it, onCerrar = { viewModel.limpiarMensaje() })
                }

                when {
                    state.cargando -> EstadoCargando("Leyendo la galería...")

                    state.error != null -> EstadoError(
                        mensaje = state.error,
                        onReintentar = { viewModel.cargarFotos() }
                    )

                    state.fotos.isEmpty() -> EstadoVacio(
                        "No hay fotos en la galería del teléfono. Toma una foto o descarga una imagen y vuelve a la app."
                    )

                    state.fotosFiltradas.isEmpty() -> EstadoVacio(
                        "No hay fotos que coincidan con \"${state.busqueda}\""
                    )

                    else -> CuadriculaFotos(
                        viewModel = viewModel,
                        onAbrirFoto = onAbrirFoto
                    )
                }
            }
        }
    }
}

@Composable
private fun Encabezado(
    total: Int,
    fecha: String?,
    modoSeleccion: Boolean,
    onBuscar: () -> Unit,
    onSeleccionar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBuscar) {
            Icon(
                painter = painterResource(R.drawable.ic_buscar),
                contentDescription = "Buscar"
            )
        }
        Button(
            onClick = onSeleccionar,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Text(if (modoSeleccion) "Cancelar" else "Seleccionar")
        }
    }
    Text(
        text = "Fotos",
        style = MaterialTheme.typography.headlineLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = if (total == 1) "1 elemento" else "$total elementos",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.weight(1f))
        if (fecha != null) {
            Text(text = soloFecha(fecha), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

// Cuadrícula de 4 columnas: cada elemento del LazyColumn es una fila con 4 fotos
@Composable
private fun CuadriculaFotos(
    viewModel: GaleriaViewModel,
    onAbrirFoto: (Long) -> Unit
) {
    val state = viewModel.uiState
    val filas = state.fotosFiltradas.chunked(4)

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(filas, key = { fila -> fila.first().id }) { fila ->
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                fila.forEach { foto ->
                    FotoMiniatura(
                        foto = foto,
                        modoSeleccion = state.modoSeleccion,
                        seleccionada = foto.id in state.seleccionadas,
                        onClick = {
                            if (state.modoSeleccion) viewModel.alternarSeleccion(foto.id)
                            else onAbrirFoto(foto.id)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                // Espacios vacíos para que la última fila no estire sus fotos
                repeat(4 - fila.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BarraSeleccion(
    cantidad: Int,
    eliminando: Boolean,
    confirmar: Boolean,
    onCompartir: () -> Unit,
    onEliminar: () -> Unit,
    onCancelarConfirmacion: () -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (confirmar) {
                Text(
                    text = "¿Eliminar $cantidad del teléfono?",
                    modifier = Modifier.weight(1f).padding(start = 8.dp)
                )
                TextButton(onClick = onCancelarConfirmacion) { Text("Cancelar") }
                TextButton(onClick = onEliminar) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            } else {
                IconButton(onClick = onCompartir, enabled = cantidad > 0) {
                    Icon(painterResource(R.drawable.ic_compartir), contentDescription = "Compartir seleccionadas")
                }
                Text(
                    text = when {
                        eliminando -> "Eliminando..."
                        cantidad == 0 -> "Toca las fotos para elegirlas"
                        cantidad == 1 -> "1 seleccionada"
                        else -> "$cantidad seleccionadas"
                    },
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onEliminar, enabled = cantidad > 0 && !eliminando) {
                    Icon(
                        painterResource(R.drawable.ic_eliminar),
                        contentDescription = "Eliminar seleccionadas",
                        tint = if (cantidad > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// Pantalla que explica para qué se pide el permiso antes de mostrar el diálogo de Android
@Composable
private fun SinPermiso(
    bloqueado: Boolean,
    onPedirPermiso: () -> Unit,
    onAbrirAjustes: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_imagen),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(72.dp)
        )
        Text(
            text = "Permite el acceso a tus fotos",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = "La galería necesita leer las imágenes del teléfono para mostrarlas. " +
                    "Las fotos no se suben a ningún servidor: solo se guardan la descripción, " +
                    "la ubicación y los favoritos que tú escribas.",
            textAlign = TextAlign.Center
        )
        if (bloqueado) {
            Text(
                text = "Negaste el permiso. Actívalo en Ajustes > Permisos > Fotos y videos.",
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
            Button(onClick = onAbrirAjustes) { Text("Abrir ajustes") }
            TextButton(onClick = onPedirPermiso) { Text("Intentar de nuevo") }
        } else {
            Button(onClick = onPedirPermiso) { Text("Permitir acceso") }
        }
    }
}

@Composable
private fun Aviso(texto: String, boton: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(texto, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            TextButton(onClick = onClick) { Text(boton) }
        }
    }
}

// Abre la pantalla de ajustes de esta app para que el usuario active el permiso a mano
private fun abrirAjustes(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    )
    context.startActivity(intent)
}
