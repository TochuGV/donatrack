package ar.edu.utn.frba.ddsi.donaciones.dto.landing;

import java.time.LocalDateTime;

public record DonacionImpactoResponse(
  Long id,
  String categoria,
  String subcategoria,
  Long cantidad,
  String urlFoto,
  String entidadBeneficiaria,
  LocalDateTime fechaRegistro
) {
}
