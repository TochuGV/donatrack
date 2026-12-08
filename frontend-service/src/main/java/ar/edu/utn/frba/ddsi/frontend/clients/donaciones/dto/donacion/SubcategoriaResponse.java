package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion;


public record SubcategoriaResponse(
  Long id,
  String nombre,
  CategoriaResponse categoria,
  String unidadDePeso
) {
}
