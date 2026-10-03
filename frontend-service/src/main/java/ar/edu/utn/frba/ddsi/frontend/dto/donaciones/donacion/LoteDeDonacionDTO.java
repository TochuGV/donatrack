package ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion;

public record LoteDeDonacionDTO(
    Long id,
    String descripcion,
    Long idDonanteHumano,
    Long idDonanteJuridico
) { }
