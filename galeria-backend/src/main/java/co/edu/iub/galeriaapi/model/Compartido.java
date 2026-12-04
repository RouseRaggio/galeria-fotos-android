package co.edu.iub.galeriaapi.model;

/** Registro de una foto compartida con un contacto o una aplicacion. */
public record Compartido(
        int id,
        long fotoId,
        String destino,
        String fecha
) {
}
