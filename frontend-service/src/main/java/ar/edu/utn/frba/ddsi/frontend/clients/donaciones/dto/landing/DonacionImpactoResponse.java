package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.landing;

import ar.edu.utn.frba.ddsi.frontend.utils.ImagenesUrl;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record DonacionImpactoResponse(
        Long id,
        String categoria,
        String subcategoria,
        Integer cantidad,
        String urlFoto,
        String entidadBeneficiaria,
        LocalDateTime fechaRegistro
) {
  private static final DateTimeFormatter FECHA_FORMATTER =
          DateTimeFormatter.ofPattern("dd/MM/yyyy");

  public DonacionImpactoResponse {
    urlFoto = ImagenesUrl.normalizar(urlFoto);
  }

  public String getFechaFormateada() {
    return fechaRegistro == null ? "-" : fechaRegistro.format(FECHA_FORMATTER);
  }

  public String getResumenImpacto() {
    int cant = cantidad == null ? 0 : cantidad;
    String base = "Donación de " + cant + " " + subcategoria.toLowerCase();
    return entidadBeneficiaria == null
            ? base + " entregada"
            : base + " entregada a " + entidadBeneficiaria;
  }
}