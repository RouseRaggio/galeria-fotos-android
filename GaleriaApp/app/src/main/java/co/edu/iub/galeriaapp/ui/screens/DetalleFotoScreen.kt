package co.edu.iub.galeriaapp.ui.screens

import android.app.Activity
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import co.edu.iub.galeriaapp.R
import co.edu.iub.galeriaapp.domain.model.Foto
import co.edu.iub.galeriaapp.ui.components.BarraSuperior
import co.edu.iub.galeriaapp.ui.components.EstadoCargando
import co.edu.iub.galeriaapp.ui.components.ImagenGaleria
import co.edu.iub.galeriaapp.ui.components.MensajeAviso
import co.edu.iub.galeriaapp.ui.components.datosTecnicos
import co.edu.iub.galeriaapp.ui.components.fechaConHora
import co.edu.iub.galeriaapp.viewModel.GaleriaViewModel

@Composable
fun DetalleFotoScreen(
    viewModel: GaleriaViewModel,
    onBack: () -> Unit,
    onCompartir: (Long) -> Unit,
    onEditar: () -> Unit
) {
    val state = viewModel.uiState
    val foto = state.fotoDetalle
    var confirmarEliminar by remember { mutableStateOf(false) }

    // Diálogo del sistema para autorizar el borrado del archivo
    val eliminarLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { resultado ->
        viewModel.confirmarEliminacion(resultado.resultCode == Activity.RESULT_OK)
    }

    fun eliminarActual() {
        val actual = foto ?: return
        viewModel.eliminar(listOf(actual.id)) { solicitud ->
            eliminarLauncher.launch(IntentSenderRequest.Builder(solicitud).build())
        }
    }

    Scaffold(
        topBar = {
            BarraSuperior(
                onBack = onBack,
                acciones = {
                    if (foto != null) {
                        IconButton(onClick = { onCompartir(foto.id) }) {
                            Icon(painterResource(R.drawable.ic_mas), contentDescription = "Más opciones")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                foto == null && state.cargandoDetalle -> EstadoCargando("Cargando foto...")

                // Se borró la última foto que quedaba
                foto == null -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("No quedan fotos en la galería", textAlign = TextAlign.Center)
                    Button(onClick = onBack) { Text("Volver") }
                }

                else -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    ) {
                        ImagenGaleria(
                            uri = foto.uri,
                            descripcion = foto.descripcion.ifBlank { "Foto ${foto.nombreArchivo}" },
                            tamanoMax = 1600,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (state.mostrarInfo) {
                            PanelInfo(
                                foto = foto,
                                onEditar = onEditar,
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }

                    if (!state.mostrarInfo) {
                        TiraMiniaturas(
                            fotos = state.fotos,
                            idActual = foto.id,
                            onElegir = { viewModel.cargarDetalle(it) }
                        )
                    }

                    state.avisoServidor?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
                        )
                    }
                    state.mensaje?.let {
                        MensajeAviso(mensaje = it, onCerrar = { viewModel.limpiarMensaje() })
                    }

                    if (confirmarEliminar) {
                        ConfirmarEliminar(
                            onCancelar = { confirmarEliminar = false },
                            onEliminar = {
                                confirmarEliminar = false
                                eliminarActual()
                            }
                        )
                    } else {
                        BarraAcciones(
                            foto = foto,
                            mostrarInfo = state.mostrarInfo,
                            ocupado = state.procesando || state.eliminando,
                            onCompartir = { onCompartir(foto.id) },
                            onFavorito = { viewModel.cambiarFavorito() },
                            onEditar = onEditar,
                            onInfo = { viewModel.alternarInfo() },
                            onEliminar = {
                                // Desde Android 11 el propio sistema pide confirmación; antes se pide aquí
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) eliminarActual()
                                else confirmarEliminar = true
                            }
                        )
                    }
                }
            }
        }
    }
}

// Tira horizontal de miniaturas para pasar de una foto a otra
@Composable
private fun TiraMiniaturas(
    fotos: List<Foto>,
    idActual: Long,
    onElegir: (Long) -> Unit
) {
    val inicio = fotos.indexOfFirst { it.id == idActual }.coerceAtLeast(0)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (inicio - 4).coerceAtLeast(0))

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(fotos, key = { it.id }) { miniatura ->
            val actual = miniatura.id == idActual
            ImagenGaleria(
                uri = miniatura.uri,
                descripcion = "Ver ${miniatura.nombreArchivo}",
                tamanoMax = 128,
                modifier = Modifier
                    .padding(horizontal = if (actual) 6.dp else 0.dp)
                    .size(width = if (actual) 40.dp else 30.dp, height = if (actual) 52.dp else 42.dp)
                    .clickable { onElegir(miniatura.id) }
            )
        }
    }
}

@Composable
private fun BarraAcciones(
    foto: Foto,
    mostrarInfo: Boolean,
    ocupado: Boolean,
    onCompartir: () -> Unit,
    onFavorito: () -> Unit,
    onEditar: () -> Unit,
    onInfo: () -> Unit,
    onEliminar: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            IconButton(onClick = onCompartir) {
                Icon(painterResource(R.drawable.ic_compartir), contentDescription = "Compartir")
            }
            IconButton(onClick = onFavorito, enabled = !ocupado) {
                Icon(
                    painter = painterResource(if (foto.favorito) R.drawable.ic_favorito else R.drawable.ic_favorito_borde),
                    contentDescription = if (foto.favorito) "Quitar de favoritos" else "Agregar a favoritos",
                    tint = if (foto.favorito) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = onEditar) {
                Icon(painterResource(R.drawable.ic_editar), contentDescription = "Editar información")
            }
            IconButton(
                onClick = onInfo,
                modifier = if (mostrarInfo) {
                    Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape)
                } else Modifier
            ) {
                Icon(painterResource(R.drawable.ic_info), contentDescription = "Información")
            }
            IconButton(onClick = onEliminar, enabled = !ocupado) {
                Icon(painterResource(R.drawable.ic_eliminar), contentDescription = "Eliminar del teléfono")
            }
        }
    }
}

// Panel con la información de la foto (se superpone a la parte baja de la imagen)
@Composable
private fun PanelInfo(
    foto: Foto,
    onEditar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEditar() },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = foto.descripcion.ifBlank { "Añadir un pie de foto" },
                    color = if (foto.descripcion.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(fechaConHora(foto.fecha), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = onEditar) { Text("Ajustar") }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(foto.album, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(foto.nombreArchivo, style = MaterialTheme.typography.bodySmall)
                    Text(datosTecnicos(foto), style = MaterialTheme.typography.bodySmall)
                    if (foto.favorito || foto.marcador) {
                        Text(
                            text = listOfNotNull(
                                if (foto.favorito) "En favoritos" else null,
                                if (foto.marcador) "Con marcador" else null
                            ).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .clickable { onEditar() },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = foto.ubicacion.ifBlank { "Añadir una ubicación..." },
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun ConfirmarEliminar(onCancelar: () -> Unit, onEliminar: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("¿Eliminar esta foto del teléfono?", modifier = Modifier.weight(1f))
            TextButton(onClick = onCancelar) { Text("Cancelar") }
            TextButton(onClick = onEliminar) {
                Text("Eliminar", color = MaterialTheme.colorScheme.error)
            }
        }
    }
}
