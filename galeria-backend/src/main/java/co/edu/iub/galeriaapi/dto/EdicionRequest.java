package co.edu.iub.galeriaapi.dto;

/** Cuerpo del PUT /photos/{id}: descripcion (pie de foto) y ubicacion. */
public record EdicionRequest(
        String descripcion,
        String ubicacion
) {
}
