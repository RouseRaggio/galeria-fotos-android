package co.edu.iub.galeriaapi.model;

/**
 * Informacion extra de una foto que el telefono no guarda.
 * La foto en si vive en la galeria del telefono; "id" es su id de MediaStore.
 */
public record FotoInfo(
        long id,
        String descripcion,
        String ubicacion,
        boolean favorito,
        boolean marcador
) {
    public static FotoInfo vacia(long id) {
        return new FotoInfo(id, "", "", false, false);
    }

    public FotoInfo conFavorito(boolean nuevoValor) {
        return new FotoInfo(id, descripcion, ubicacion, nuevoValor, marcador);
    }

    public FotoInfo conMarcador(boolean nuevoValor) {
        return new FotoInfo(id, descripcion, ubicacion, favorito, nuevoValor);
    }

    public FotoInfo conDetalles(String nuevaDescripcion, String nuevaUbicacion) {
        return new FotoInfo(id, nuevaDescripcion, nuevaUbicacion, favorito, marcador);
    }
}
