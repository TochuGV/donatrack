package ar.edu.utn.frba.ddsi.frontend.donaciones.dto.donacion;


public record SubcategoriaResponse(
  Long id,
  String nombre,
  CategoriaResponse categoria,
  String unidadDePeso
) {
}
