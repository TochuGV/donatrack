package ar.edu.utn.frba.ddsi.frontend.users.admin.dto;

import java.time.LocalDate;

public record FiltrosHistorialDonacionesDTO(
    String q,
    LocalDate desde,
    LocalDate hasta,
    String estado,
    Long idCategoria,
    Long idSubcategoria
) {
  public boolean esPeriodoPersonalizado() {
    return desde != null || hasta != null;
  }
}
