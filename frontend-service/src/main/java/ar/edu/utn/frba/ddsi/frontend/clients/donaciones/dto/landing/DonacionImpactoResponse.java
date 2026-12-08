package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.landing;

import ar.edu.utn.frba.ddsi.frontend.utils.ImagenesUrl;

public record DonacionImpactoResponse(
        Long id,
        String categoria,
        String subcategoria,
        Integer cantidad,
        String urlFoto,
        String entidadBeneficiaria
) {
  public DonacionImpactoResponse {
    urlFoto = ImagenesUrl.normalizar(urlFoto);
  }

  // En realidad sí están siendo usados, pero el compilador no lo detecta porque son usados en Thymeleaf
  @SuppressWarnings("unused")
  public boolean tieneFoto() {
    return urlFoto != null && !urlFoto.isBlank();
  }

  @SuppressWarnings("unused")
  public String getDetalleBien() {
    int cant = cantidad == null ? 0 : cantidad;
    String sub = (subcategoria == null || subcategoria.isBlank())
            ? "bienes"
            : subcategoria.toLowerCase(java.util.Locale.ROOT);
    return cant + " " + sub;
  }

}
