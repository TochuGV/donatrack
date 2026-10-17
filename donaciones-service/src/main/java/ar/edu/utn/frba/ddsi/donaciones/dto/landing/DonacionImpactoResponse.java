package ar.edu.utn.frba.ddsi.donaciones.dto.landing;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import java.time.LocalDateTime;

public record DonacionImpactoResponse(
  Long id,
  String categoria,
  String subcategoria,
  String descripcion,
  Long cantidad,
  Unidad unidadDeMedida,
  String urlFoto,
  String entidadBeneficiaria,
  LocalDateTime fechaRegistro
) {
}
