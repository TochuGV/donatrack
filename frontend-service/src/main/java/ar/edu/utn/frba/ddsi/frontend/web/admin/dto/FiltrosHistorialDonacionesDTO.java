package ar.edu.utn.frba.ddsi.frontend.web.admin.dto;

import java.time.LocalDate;

public record FiltrosHistorialDonacionesDTO(
    String q,
    LocalDate desde,
    LocalDate hasta,
    String estado,
    Long idCategoria,
    Long idSubcategoria,
    String preset,
    boolean esPeriodoPersonalizado
) {
  public FiltrosHistorialDonacionesDTO(
      String q,
      LocalDate desde,
      LocalDate hasta,
      String estado,
      Long idCategoria,
      Long idSubcategoria
  ) {
    this(q, desde, hasta, estado, idCategoria, idSubcategoria, "30d", false);
  }
}
