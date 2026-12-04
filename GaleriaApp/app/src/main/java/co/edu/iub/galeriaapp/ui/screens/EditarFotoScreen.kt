package co.edu.iub.galeriaapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import co.edu.iub.galeriaapp.ui.components.BarraSuperior
import co.edu.iub.galeriaapp.ui.components.EstadoVacio
import co.edu.iub.galeriaapp.ui.components.ImagenGaleria
import co.edu.iub.galeriaapp.ui.components.fechaConHora
import co.edu.iub.galeriaapp.ui.state.GaleriaUiState
import co.edu.iub.galeriaapp.viewModel.GaleriaViewModel

// Formulario con validación para el pie de foto y la ubicación (PUT /photos/{id})
@Composable
fun EditarFotoScreen(
    viewModel: GaleriaViewModel,
    onBack: () -> Unit
) {
    val state = viewModel.uiState
    val foto = state.fotoDetalle

    Scaffold(
        topBar = { BarraSuperior(titulo = "Editar información", onBack = onBack) }
    ) { innerPadding ->
        if (foto == null) {
            Column(Modifier.padding(innerPadding)) { EstadoVacio("La foto ya no está disponible") }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ImagenGaleria(
                    uri = foto.uri,
                    descripcion = "Foto que se está editando",
                    tamanoMax = 256,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column {
                    Text(foto.nombreArchivo, fontWeight = FontWeight.SemiBold)
                    Text(fechaConHora(foto.fecha), style = MaterialTheme.typography.bodySmall)
                    Text(foto.album, style = MaterialTheme.typography.bodySmall)
                }
            }

            OutlinedTextField(
                value = state.descripcionEditada,
                onValueChange = { viewModel.cambiarDescripcion(it) },
                label = { Text("Pie de foto") },
                isError = state.errorDescripcion != null,
                supportingText = {
                    Text(
                        state.errorDescripcion
                            ?: "${state.descripcionEditada.length}/${GaleriaUiState.MAX_DESCRIPCION}"
                    )
                },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = state.ubicacionEditada,
                onValueChange = { viewModel.cambiarUbicacion(it) },
                label = { Text("Ubicación") },
                placeholder = { Text("Ej.: Barranquilla") },
                isError = state.errorUbicacion != null,
                supportingText = {
                    Text(state.errorUbicacion ?: "Ciudad o lugar general, sin direcciones exactas")
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            state.errorGuardar?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            Button(
                onClick = { viewModel.guardarEdicion(onGuardado = onBack) },
                enabled = !state.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (state.guardando) "Guardando..." else "Guardar")
            }
            OutlinedButton(
                onClick = onBack,
                enabled = !state.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cancelar")
            }
        }
    }
}
