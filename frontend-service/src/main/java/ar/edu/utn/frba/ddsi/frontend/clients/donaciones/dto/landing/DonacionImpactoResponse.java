package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.landing;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.enums.UnidadDeMedida;
import ar.edu.utn.frba.ddsi.frontend.utils.ImagenesUrl;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record DonacionImpactoResponse(
        Long id,
        String categoria,
        String subcategoria,
        String descripcion,
        Integer cantidad,
        UnidadDeMedida unidadDeMedida,
        String urlFoto,
        String entidadBeneficiaria,
        LocalDateTime fechaRegistro
) {
  private static final DateTimeFormatter FECHA_FORMATTER =
          DateTimeFormatter.ofPattern("dd/MM/yyyy");

  public DonacionImpactoResponse {
    urlFoto = ImagenesUrl.normalizar(urlFoto);
  }

  public String getUnidadFormateada() {
    return unidadDeMedida == null ? "" : unidadDeMedida.getEtiqueta();
  }

  public String getFechaFormateada() {
    return fechaRegistro == null ? "-" : fechaRegistro.format(FECHA_FORMATTER);
  }

  public String getResumenImpacto() {
    String base = cantidad + " " + getUnidadFormateada() + " de " + subcategoria;
    return entidadBeneficiaria == null
            ? base + " entregados"
            : base + " entregados a " + entidadBeneficiaria;
  }
}