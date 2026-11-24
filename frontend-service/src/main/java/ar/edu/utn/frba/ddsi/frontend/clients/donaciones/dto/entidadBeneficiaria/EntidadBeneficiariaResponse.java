package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.donacion.FotoDTO;
import java.util.List;

public record EntidadBeneficiariaResponse(
    Long id,
    String razonSocial,
    String descripcion,
    UbicacionDTO ubicacion,
    DireccionDTO direccion,
    String telefono,
    FotoDTO foto,
    List<RepresentanteDTO> representantes
) {
}
