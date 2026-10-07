package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;

public record SubcategoriaResponse(
  Long id,
  String nombre,
  CategoriaResponse categoria,
  Unidad unidadDePeso
) {
}
