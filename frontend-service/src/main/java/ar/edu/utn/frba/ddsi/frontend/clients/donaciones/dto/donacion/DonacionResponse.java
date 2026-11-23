package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDate;
import java.time.LocalDateTime;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.necesidad.EntidadBeneficiariaDTO;

@JsonIgnoreProperties(ignoreUnknown = true)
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
