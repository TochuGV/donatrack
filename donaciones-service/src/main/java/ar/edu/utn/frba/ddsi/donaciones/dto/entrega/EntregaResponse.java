package ar.edu.utn.frba.ddsi.donaciones.dto.entrega;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;

public record EntregaResponse(
    Long donacionId,
    ContactoEntregaDTO contactoDonante,
    ContactoEntregaDTO contactoEntidad,
    Long idDonanteHumano,
    Long idDonanteJuridico,
    Long idEntidad,
    UbicacionDTO ubicacion,
    DireccionDTO direccion,
    Double volumen,
    Double peso
) {
}
