package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import java.time.LocalDateTime;

public record DonacionLote(
    Long idDonacion,
    String categoria,
    String subcategoria,
    Integer cantidad,
    LocalDateTime fechaRegistro
) {
}
