package ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion;


public record SubcategoriaResponse(
  Long id,
  String nombre,
  CategoriaResponse categoria,
  String unidadDePeso
) {
}
