package ar.edu.utn.frba.ddsi.donaciones.dto.entrega;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.personaDonante.MedioContactoDTO;

public record EntregaResponse(
    Long donacionId,
    MedioContactoDTO contactoDonante,
    MedioContactoDTO contactoDestinatario,
    UbicacionDTO ubicacion,
    DireccionDTO direccion,
    Double volumen,
    Double peso
) {
}
