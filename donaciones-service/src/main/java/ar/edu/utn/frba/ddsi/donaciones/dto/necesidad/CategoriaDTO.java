package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.TipoDeProducto;

public record CategoriaDTO(
    String nombre,
    TipoDeProducto tipoDeProducto,
    Long categoriaId
) {
}
