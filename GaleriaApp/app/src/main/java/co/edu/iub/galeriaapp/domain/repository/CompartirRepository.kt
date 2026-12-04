package co.edu.iub.galeriaapp.domain.repository

import co.edu.iub.galeriaapp.domain.model.Compartido
import co.edu.iub.galeriaapp.domain.model.Contacto

interface CompartirRepository {
    suspend fun listarContactos(): List<Contacto>
    suspend fun compartir(fotoId: Long, destino: String): Compartido
}
