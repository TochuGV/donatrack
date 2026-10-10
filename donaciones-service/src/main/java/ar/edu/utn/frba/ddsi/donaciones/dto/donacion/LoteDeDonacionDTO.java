package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

public record LoteDeDonacionDTO(
    Long id,
    String descripcion,
    Long idDonanteHumano,
    Long idDonanteJuridico,
    String nombreDonante
) {
  public LoteDeDonacionDTO(Long id, String descripcion, Long idDonanteHumano, Long idDonanteJuridico) {
    this(id, descripcion, idDonanteHumano, idDonanteJuridico, null);
  }
}
