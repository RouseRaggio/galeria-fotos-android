package co.edu.iub.galeriaapi.repository;

import co.edu.iub.galeriaapi.model.Compartido;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/** Guarda en memoria cada vez que se comparte una foto. */
@Repository
public class CompartidoRepository {

    private final List<Compartido> compartidos = new ArrayList<>();
    private int siguienteId = 501;

    public synchronized Compartido guardar(long fotoId, String destino, String fecha) {
        Compartido compartido = new Compartido(siguienteId, fotoId, destino, fecha);
        siguienteId++;
        compartidos.add(compartido);
        return compartido;
    }

    public synchronized List<Compartido> listar() {
        return new ArrayList<>(compartidos);
    }
}
