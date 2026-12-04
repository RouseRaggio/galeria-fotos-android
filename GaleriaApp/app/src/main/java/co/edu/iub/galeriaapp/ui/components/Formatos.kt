package co.edu.iub.galeriaapp.ui.components

import co.edu.iub.galeriaapp.domain.model.Foto

private val MESES = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")

// "2025-07-21 11:42" -> "21 jul 2025"
fun soloFecha(fecha: String): String {
    val partes = fecha.split(" ")[0].split("-")
    if (partes.size != 3) return fecha
    val mes = MESES.getOrNull((partes[1].toIntOrNull() ?: 0) - 1) ?: partes[1]
    return "${partes[2].toIntOrNull() ?: partes[2]} $mes ${partes[0]}"
}

// "2025-07-21 11:42" -> "21 jul 2025 · 11:42"
fun fechaConHora(fecha: String): String {
    val hora = fecha.split(" ").getOrNull(1) ?: return soloFecha(fecha)
    return "${soloFecha(fecha)} · $hora"
}

// "12.2 MP · 3024 × 4032 · 2.1 MB"
fun datosTecnicos(foto: Foto): String {
    val tamano = if (foto.tamanoMb < 0.1) "menos de 0.1 MB" else "${foto.tamanoMb} MB"
    if (foto.ancho == 0 || foto.alto == 0) return tamano
    return "${foto.megapixeles} MP · ${foto.ancho} × ${foto.alto} · $tamano"
}

// "Laura Pérez" -> "LP"
fun iniciales(nombre: String): String {
    return nombre.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
}
