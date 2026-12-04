package co.edu.iub.galeriaapi.repository;

import co.edu.iub.galeriaapi.model.FotoInfo;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Repositorio en memoria de la informacion extra de las fotos, indexada por el id de MediaStore.
 * Los datos se pierden al reiniciar el servidor: es un prototipo.
 */
@Repository
public class FotoInfoRepository {

    private final Map<Long, FotoInfo> infos = new LinkedHashMap<>();

    public synchronized List<FotoInfo> listar() {
        return new ArrayList<>(infos.values());
    }

    public synchronized Optional<FotoInfo> buscarPorId(long id) {
        return Optional.ofNullable(infos.get(id));
    }

    public synchronized FotoInfo guardar(FotoInfo info) {
        infos.put(info.id(), info);
        return info;
    }

    public synchronized void eliminar(long id) {
        infos.remove(id);
    }
}
