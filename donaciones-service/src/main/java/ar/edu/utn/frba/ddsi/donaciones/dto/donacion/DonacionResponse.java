package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record DonacionResponse(
    Long id,
    LoteDeDonacionDTO lote,
    String categoria,
    String subcategoria,
    FotoDTO foto,
    LocalDate fechaVencimiento,
    String estadoDeUso,
    Integer cantidad,
    String unidadDeMedida,
    String estadoDonacion,
    LocalDateTime fechaRegistro
) {
}
