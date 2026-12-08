package ar.edu.utn.frba.ddsi.incentivos.dto.donacion;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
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
