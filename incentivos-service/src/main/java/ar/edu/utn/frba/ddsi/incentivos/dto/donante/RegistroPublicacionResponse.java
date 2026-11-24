package ar.edu.utn.frba.ddsi.incentivos.dto.donante;

import java.time.LocalDateTime;

public record RegistroPublicacionResponse(
    boolean publicada,
    Long id,
    String redSocial,
    String contenido,
    String descripcion,
    LocalDateTime fechaPublicacion
) {
  public static RegistroPublicacionResponse noPublicada() {
    return new RegistroPublicacionResponse(false, null, null, null, null, null);
  }
}
