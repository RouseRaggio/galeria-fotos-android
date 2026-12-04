package co.edu.iub.galeriaapi.controller;

import co.edu.iub.galeriaapi.dto.CompartirRequest;
import co.edu.iub.galeriaapi.model.Compartido;
import co.edu.iub.galeriaapi.model.Contacto;
import co.edu.iub.galeriaapi.repository.ContactoRepository;
import co.edu.iub.galeriaapi.service.FotoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de la hoja "Compartir".
 *  GET  /contacts -> contactos frecuentes
 *  POST /shares   -> registra que una foto se compartio (201)
 */
@RestController
public class CompartirController {

    private final ContactoRepository contactoRepository;
    private final FotoService fotoService;

    public CompartirController(ContactoRepository contactoRepository, FotoService fotoService) {
        this.contactoRepository = contactoRepository;
        this.fotoService = fotoService;
    }

    @GetMapping("/contacts")
    public List<Contacto> listarContactos() {
        return contactoRepository.listar();
    }

    @PostMapping("/shares")
    @ResponseStatus(HttpStatus.CREATED)
    public Compartido compartir(@RequestBody CompartirRequest request) {
        return fotoService.compartir(request);
    }
}
