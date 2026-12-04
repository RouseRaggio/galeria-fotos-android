package co.edu.iub.galeriaapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import co.edu.iub.galeriaapp.R
import co.edu.iub.galeriaapp.domain.model.Foto

// Cuadro de la cuadrícula de fotos. En modo selección muestra un círculo para marcarla.
@Composable
fun FotoMiniatura(
    foto: Foto,
    modoSeleccion: Boolean,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clickable { onClick() }
    ) {
        ImagenGaleria(
            uri = foto.uri,
            descripcion = foto.descripcion.ifBlank { "Foto ${foto.nombreArchivo}" },
            tamanoMax = 256,
            modifier = Modifier.fillMaxSize()
        )

        if (foto.favorito) {
            Icon(
                painter = painterResource(R.drawable.ic_favorito),
                contentDescription = "Favorita",
                tint = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(4.dp)
                    .size(16.dp)
            )
        }

        if (modoSeleccion) {
            if (seleccionada) {
                // Se oscurece la foto para que se note que está marcada
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.35f))
                )
                Icon(
                    painter = painterResource(R.drawable.ic_seleccionada),
                    contentDescription = "Seleccionada",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                        .size(24.dp)
                        .background(Color.White, CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(20.dp)
                        .border(2.dp, Color.White, CircleShape)
                )
            }
        }
    }
}
