package ar.edu.utn.frba.ddsi.incentivos.dto.donacion;

import java.time.LocalDateTime;

public record DonacionDTO(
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
