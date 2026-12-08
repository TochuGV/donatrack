package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante;

import ar.edu.utn.frba.ddsi.frontend.utils.ImagenesUrl;

public record ImagenDTO(
    String descripcion,
    String url
) {
  public ImagenDTO {
    url = ImagenesUrl.normalizar(url);
  }

  @SuppressWarnings("unused")
  public boolean tieneUrl() {
    return url != null && !url.isBlank();
  }
}
