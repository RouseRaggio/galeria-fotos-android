package co.edu.iub.galeriaapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import co.edu.iub.galeriaapp.R
import co.edu.iub.galeriaapp.ui.components.AvatarDestino
import co.edu.iub.galeriaapp.ui.components.BarraSuperior
import co.edu.iub.galeriaapp.ui.components.EstadoCargando
import co.edu.iub.galeriaapp.ui.components.EstadoVacio
import co.edu.iub.galeriaapp.ui.components.ImagenGaleria
import co.edu.iub.galeriaapp.ui.components.MensajeAviso
import co.edu.iub.galeriaapp.ui.components.compartirConSistema
import co.edu.iub.galeriaapp.viewModel.CompartirViewModel
import co.edu.iub.galeriaapp.viewModel.GaleriaViewModel

@Composable
fun CompartirScreen(
    galeriaViewModel: GaleriaViewModel,
    compartirViewModel: CompartirViewModel,
    fotoId: Long,
    onCerrar: () -> Unit
) {
    val context = LocalContext.current
    val galeria = galeriaViewModel.uiState
    val state = compartirViewModel.uiState
    val foto = galeriaViewModel.buscarFoto(fotoId)

    Scaffold(
        topBar = { BarraSuperior(onBack = onCerrar) }
    ) { innerPadding ->
        if (foto == null) {
            Column(Modifier.padding(innerPadding)) {
                EstadoVacio("La foto ya no está en la galería")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ImagenGaleria(
                uri = foto.uri,
                descripcion = foto.descripcion.ifBlank { "Foto a compartir" },
                tamanoMax = 1024,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onCerrar) { Text("Cancelar") }
                Text(
                    text = "Compartir",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
                // Listo: POST /shares y, si el servidor lo registra, se abre la hoja de Android para enviarla
                TextButton(
                    onClick = {
                        compartirViewModel.compartir(foto.id) {
                            compartirConSistema(context, listOf(foto.uri))
                        }
                    },
                    enabled = !state.enviando && state.compartido == null
                ) {
                    Text(if (state.enviando) "Enviando..." else "Listo", fontWeight = FontWeight.SemiBold)
                }
            }

            // Contactos frecuentes (GET /contacts)
            when {
                state.cargandoContactos -> EstadoCargando("Cargando contactos...")
                state.errorContactos != null -> Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        state.errorContactos,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { compartirViewModel.cargarContactos() }) { Text("Reintentar") }
                }
                else -> LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.contactos, key = { it.id }) { contacto ->
                        AvatarDestino(
                            nombre = contacto.nombre,
                            detalle = contacto.detalle,
                            seleccionado = state.destinoSeleccionado == contacto.nombre,
                            onClick = { compartirViewModel.seleccionarDestino(contacto.nombre) }
                        )
                    }
                }
            }

            Text(
                text = "Elige un contacto y toca Listo: el envío queda registrado y se abre el menú de " +
                        "Android para mandarla por la app que prefieras.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            state.errorEnvio?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            state.compartido?.let {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "Envío #${it.id} registrado: compartida con ${it.destino} el ${it.fecha}",
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            // Abre directamente la hoja de compartir del sistema (sin registrar en el servidor)
            OutlinedButton(
                onClick = { compartirConSistema(context, listOf(foto.uri)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Icon(
                    painterResource(R.drawable.ic_compartir),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Text("  Más aplicaciones...")
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column {
                    FilaAccion(
                        icono = R.drawable.ic_marcador,
                        texto = if (foto.marcador) "Quitar marcador" else "Agregar marcador",
                        onClick = { galeriaViewModel.cambiarMarcador() }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 52.dp))
                    FilaAccion(
                        icono = R.drawable.ic_estrella,
                        texto = if (foto.favorito) "Quitar de favoritos" else "Agregar a favoritos",
                        onClick = { galeriaViewModel.cambiarFavorito() }
                    )
                    HorizontalDivider(modifier = Modifier.padding(start = 52.dp))
                    FilaAccion(
                        icono = R.drawable.ic_agregar_inicio,
                        texto = "Agregar a pantalla de inicio",
                        onClick = { galeriaViewModel.agregarPantallaInicio() }
                    )
                }
            }

            galeria.mensaje?.let {
                MensajeAviso(mensaje = it, onCerrar = { galeriaViewModel.limpiarMensaje() })
            }
        }
    }
}

@Composable
private fun FilaAccion(icono: Int, texto: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(painterResource(icono), contentDescription = null, modifier = Modifier.size(20.dp))
        Text(texto)
    }
}
