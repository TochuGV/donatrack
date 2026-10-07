package ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.donacion;

public record LoteDeDonacionDTO(
    Long idLote,
    String descripcion,
    Long idDonanteHumano,
    Long idDonanteJuridico
) {
}
