package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.FotoDTO;
import java.time.LocalDate;

public record DonacionRecibidaResponse(
    Long id,
    String categoria,
    String tipoProducto,
    String subcategoria,
    Integer cantidad,
    String unidadDeMedida,
    LocalDate fechaEntrega,
    FotoDTO foto
) {
}
