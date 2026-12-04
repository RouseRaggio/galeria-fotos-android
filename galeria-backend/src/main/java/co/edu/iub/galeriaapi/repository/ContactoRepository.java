package co.edu.iub.galeriaapi.repository;

import co.edu.iub.galeriaapi.model.Contacto;
import org.springframework.stereotype.Repository;

import java.util.List;

/** Contactos frecuentes ficticios para la hoja de "Compartir". */
@Repository
public class ContactoRepository {

    private final List<Contacto> contactos = List.of(
            new Contacto(1, "Laura Pérez", ""),
            new Contacto(2, "Andrés Gómez", ""),
            new Contacto(3, "Familia", "4 personas"),
            new Contacto(4, "Camila Rojas", ""),
            new Contacto(5, "Grupo del curso", "12 personas"),
            new Contacto(6, "Mateo Díaz", "")
    );

    public List<Contacto> listar() {
        return contactos;
    }
}
