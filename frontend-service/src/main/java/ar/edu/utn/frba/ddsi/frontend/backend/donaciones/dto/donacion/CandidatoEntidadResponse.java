package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion;

import java.util.List;

public record CandidatoEntidadResponse(
    Long id,
    String razonSocial,
    String direccion,
    String telefono,
    List<NecesidadCandidataDTO> necesidades
) {
  public record NecesidadCandidataDTO(
      Long id,
      String subcategoria,
      String descripcion,
      Integer cantidadObjetivo,
      Integer cantidadProgreso
  ) {}
}
