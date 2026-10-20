package ar.edu.utn.frba.ddsi.frontend.clients.incentivos.dto.donacion;

import java.time.LocalDateTime;

public record DonacionResponse(
    Long idDonacion,
    LoteDeDonacionDTO lote,
    String categoria,
    String subcategoria,
    Integer cantidad,
    String unidadDeMedida,
    String estadoDonacion,
    LocalDateTime fechaRegistro
) {
}
