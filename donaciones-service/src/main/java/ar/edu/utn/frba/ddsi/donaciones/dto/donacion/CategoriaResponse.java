package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.TipoDeProducto;

public record CategoriaResponse(
  Long id,
  String nombre,
  TipoDeProducto tipoProducto
) {
}
