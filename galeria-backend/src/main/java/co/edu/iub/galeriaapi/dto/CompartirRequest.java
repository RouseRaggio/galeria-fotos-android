package co.edu.iub.galeriaapi.dto;

/** Cuerpo del POST /shares */
public record CompartirRequest(
        Long fotoId,
        String destino
) {
}
