package co.edu.iub.galeriaapi.controller;

import co.edu.iub.galeriaapi.dto.EdicionRequest;
import co.edu.iub.galeriaapi.dto.FavoritoRequest;
import co.edu.iub.galeriaapi.dto.MarcadorRequest;
import co.edu.iub.galeriaapi.model.FotoInfo;
import co.edu.iub.galeriaapi.service.FotoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de la informacion extra de las fotos. {id} es el id de la foto en la galeria del telefono.
 *  GET    /photos                -> toda la informacion guardada
 *  GET    /photos/{id}           -> informacion de una foto (vacia si aun no tiene)
 *  PUT    /photos/{id}           -> guarda descripcion y ubicacion (400 si no son validas)
 *  PUT    /photos/{id}/favorite  -> marca o quita de favoritos
 *  PUT    /photos/{id}/bookmark  -> agrega o quita el marcador
 *  DELETE /photos/{id}           -> borra la informacion de una foto eliminada del telefono (204)
 */
@RestController
@RequestMapping("/photos")
public class FotoController {

    private final FotoService fotoService;

    public FotoController(FotoService fotoService) {
        this.fotoService = fotoService;
    }

    @GetMapping
    public List<FotoInfo> listar() {
        return fotoService.listar();
    }

    @GetMapping("/{id}")
    public FotoInfo obtener(@PathVariable long id) {
        return fotoService.obtener(id);
    }

    @PutMapping("/{id}")
    public FotoInfo editar(@PathVariable long id, @RequestBody EdicionRequest request) {
        return fotoService.editar(id, request);
    }

    @PutMapping("/{id}/favorite")
    public FotoInfo cambiarFavorito(@PathVariable long id, @RequestBody FavoritoRequest request) {
        return fotoService.cambiarFavorito(id, request.favorito());
    }

    @PutMapping("/{id}/bookmark")
    public FotoInfo cambiarMarcador(@PathVariable long id, @RequestBody MarcadorRequest request) {
        return fotoService.cambiarMarcador(id, request.marcador());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable long id) {
        fotoService.eliminar(id);
    }
}
