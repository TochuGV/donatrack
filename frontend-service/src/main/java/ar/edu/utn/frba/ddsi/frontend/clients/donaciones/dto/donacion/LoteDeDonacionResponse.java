package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion;

import java.util.List;

public record LoteDeDonacionResponse(
    Long id,
    String descripcion,
    Long idDonanteHumano,
    Long idDonanteJuridico,
    List<DonacionResponse> donaciones
) {}
