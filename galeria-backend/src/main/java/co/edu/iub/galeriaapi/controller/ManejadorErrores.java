package co.edu.iub.galeriaapi.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

/**
 * Convierte los errores (400 validacion, 404 no encontrado) en un JSON simple:
 * { "status": 400, "mensaje": "La descripcion no puede superar..." }
 */
@RestControllerAdvice
public class ManejadorErrores {

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, Object>> manejar(ResponseStatusException e) {
        String mensaje = e.getReason() != null ? e.getReason() : "Error en la solicitud";
        return ResponseEntity
                .status(e.getStatusCode())
                .body(Map.of(
                        "status", e.getStatusCode().value(),
                        "mensaje", mensaje
                ));
    }
}
