package ar.edu.utn.frba.ddsi.donaciones.dto.donacion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.EntidadBeneficiariaDTO;

public record DonacionResponse(
    Long id,
    LoteDeDonacionDTO lote,
    String categoria,
    String subcategoria,
    FotoDTO foto,
    LocalDate fechaVencimiento,
    String estadoDeUso,
    Integer cantidad,
    Double pesoTotal,
    String unidadDeMedida,
    String estadoDonacion,
    LocalDateTime fechaRegistro,
    EntidadBeneficiariaDTO entidadBeneficiaria
) {
}
