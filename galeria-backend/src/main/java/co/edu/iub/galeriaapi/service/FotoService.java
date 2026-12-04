package co.edu.iub.galeriaapi.service;

import co.edu.iub.galeriaapi.dto.CompartirRequest;
import co.edu.iub.galeriaapi.dto.EdicionRequest;
import co.edu.iub.galeriaapi.model.Compartido;
import co.edu.iub.galeriaapi.model.FotoInfo;
import co.edu.iub.galeriaapi.repository.CompartidoRepository;
import co.edu.iub.galeriaapi.repository.FotoInfoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Reglas de negocio: validaciones de la informacion extra y registro de compartidos. */
@Service
public class FotoService {

    public static final int MAX_DESCRIPCION = 150;
    public static final int MAX_UBICACION = 60;

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final FotoInfoRepository infoRepository;
    private final CompartidoRepository compartidoRepository;

    public FotoService(FotoInfoRepository infoRepository, CompartidoRepository compartidoRepository) {
        this.infoRepository = infoRepository;
        this.compartidoRepository = compartidoRepository;
    }

    public List<FotoInfo> listar() {
        return infoRepository.listar();
    }

    // Si la foto todavia no tiene informacion guardada se devuelve una vacia (no es un error)
    public FotoInfo obtener(long id) {
        return infoRepository.buscarPorId(id).orElse(FotoInfo.vacia(id));
    }

    // PUT /photos/{id}: guarda el pie de foto y la ubicacion
    public FotoInfo editar(long id, EdicionRequest request) {
        String descripcion = request.descripcion() == null ? "" : request.descripcion().trim();
        String ubicacion = request.ubicacion() == null ? "" : request.ubicacion().trim();

        if (descripcion.length() > MAX_DESCRIPCION) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La descripción no puede superar " + MAX_DESCRIPCION + " caracteres");
        }
        if (ubicacion.length() > MAX_UBICACION) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La ubicación no puede superar " + MAX_UBICACION + " caracteres");
        }
        if (!ubicacion.isEmpty() && ubicacion.length() < 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La ubicación debe tener al menos 3 caracteres");
        }
        // Minimizacion de datos: no se guardan direcciones exactas ni telefonos
        if (ubicacion.chars().filter(Character::isDigit).count() >= 7) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No escribas direcciones exactas ni números de teléfono");
        }
        return infoRepository.guardar(obtener(id).conDetalles(descripcion, ubicacion));
    }

    public FotoInfo cambiarFavorito(long id, Boolean favorito) {
        if (favorito == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el campo favorito");
        }
        return infoRepository.guardar(obtener(id).conFavorito(favorito));
    }

    public FotoInfo cambiarMarcador(long id, Boolean marcador) {
        if (marcador == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el campo marcador");
        }
        return infoRepository.guardar(obtener(id).conMarcador(marcador));
    }

    // Se llama despues de borrar el archivo en el telefono, para no dejar informacion huerfana
    public void eliminar(long id) {
        infoRepository.eliminar(id);
    }

    // POST /shares: registra con quien se compartio la foto
    public Compartido compartir(CompartirRequest request) {
        if (request.fotoId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el id de la foto");
        }
        String destino = request.destino() == null ? "" : request.destino().trim();
        if (destino.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Elige con quién compartir la foto");
        }
        String fecha = LocalDateTime.now(ZoneId.of("America/Bogota")).format(FORMATO_FECHA);
        return compartidoRepository.guardar(request.fotoId(), destino, fecha);
    }
}
