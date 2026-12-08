package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donante;

import java.time.LocalDate;

public record MisionCompletadaResponse(
    Integer nroMisionCompletada,
    String tipo,
    String nombre,
    Integer cantidadObjetivo,
    LocalDate fechaCompletada,
    String insignia,
    ImagenDTO imagen,
    RegistroPublicacionDTO registroPublicacion
) {
  @SuppressWarnings("unused")
  public boolean tieneImagen() {
    return imagen != null && imagen.tieneUrl();
  }
}
