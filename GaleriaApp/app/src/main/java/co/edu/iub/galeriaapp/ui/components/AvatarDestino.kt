package co.edu.iub.galeriaapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val COLORES = listOf(
    Color(0xFF5B8DEF), Color(0xFFEF7D5B), Color(0xFF4DB38A),
    Color(0xFFB36BD6), Color(0xFFE5A93B), Color(0xFF4AA8C9)
)

// Color fijo según el texto, para que cada contacto o aplicación tenga siempre el mismo color
fun colorPara(texto: String): Color = COLORES[Math.floorMod(texto.hashCode(), COLORES.size)]

// Círculo con iniciales + nombre. Se usa para contactos y para aplicaciones de destino.
@Composable
fun AvatarDestino(
    nombre: String,
    detalle: String,
    seleccionado: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(76.dp)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .border(
                    width = 3.dp,
                    color = if (seleccionado) MaterialTheme.colorScheme.primary else Color.Transparent,
                    shape = CircleShape
                )
                .background(colorPara(nombre), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = iniciales(nombre),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
        }
        Text(
            text = nombre,
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal
        )
        if (detalle.isNotBlank()) {
            Text(
                text = detalle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
