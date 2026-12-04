package co.edu.iub.galeriaapi.dto;

/** Cuerpo del PUT /photos/{id}/favorite */
public record FavoritoRequest(
        Boolean favorito
) {
}
