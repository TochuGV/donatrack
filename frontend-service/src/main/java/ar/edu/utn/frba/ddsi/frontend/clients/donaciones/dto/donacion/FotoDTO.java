package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion;

import ar.edu.utn.frba.ddsi.frontend.utils.ImagenesUrl;

public record FotoDTO(
    String url,
    String descripcion
) {
  public FotoDTO {
    url = ImagenesUrl.normalizar(url);
  }
}
