package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import java.time.LocalDateTime;

public record DonacionLote( //FIXME: Sin usos, borrar?
    Long idDonacion,
    String categoria,
    String subcategoria,
    Integer cantidad,
    LocalDateTime fechaRegistro
) {
}
