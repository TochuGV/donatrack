package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion;

public record LoteDeDonacionDTO(
    Long id,
    String descripcion,
    Long idDonanteHumano,
    Long idDonanteJuridico,
    String nombreDonante
) {
}
