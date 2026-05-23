package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import java.util.List;

public record LoteDeDonacionResponse(
    Long idLote,
    String descripcion,
    Long idDonanteHumano,
    Long idDonanteJuridico,
    List<DonacionResponse> donaciones
) {}
