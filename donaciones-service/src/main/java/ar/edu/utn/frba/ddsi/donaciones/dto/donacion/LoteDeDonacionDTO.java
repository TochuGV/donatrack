package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

public record LoteDeDonacionDTO(
    Long idLote,
    String descripcion,
    Long idDonanteHumano,
    Long idDonanteJuridico
) { }
