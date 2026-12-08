package ar.edu.utn.frba.ddsi.donaciones.dto.landing;

public record DonacionImpactoResponse(
  Long id,
  String categoria,
  String subcategoria,
  Long cantidad,
  String urlFoto,
  String entidadBeneficiaria
) {
}
