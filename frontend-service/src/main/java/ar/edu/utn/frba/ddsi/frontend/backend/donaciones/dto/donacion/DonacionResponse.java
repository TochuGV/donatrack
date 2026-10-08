package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.necesidad.EntidadBeneficiariaDTO;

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
    LocalDateTime fechaRegistro,
    EntidadBeneficiariaDTO entidadBeneficiaria
) {
}
