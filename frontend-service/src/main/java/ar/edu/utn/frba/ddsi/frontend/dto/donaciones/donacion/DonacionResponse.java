package ar.edu.utn.frba.ddsi.frontend.dto.donaciones.donacion;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record DonacionResponse(
    Long id,
    LoteDeDonacionDTO lote,
    String categoria,
    String subcategoria,
    LocalDate fechaVencimiento,
    String estadoDeUso,
    Integer cantidad,
    String unidadDeMedida,
    String estadoDonacion,
    LocalDateTime fechaRegistro
) {
}
