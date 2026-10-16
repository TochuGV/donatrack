package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donacion;

public record LoteDeDonacionDTO(
    Long idLote,
    String descripcion,
    Long idDonanteHumano,
    Long idDonanteJuridico
) {
}
