package ar.edu.utn.frba.ddsi.frontend.dto.donaciones.entidadBeneficiaria;

import java.util.List;

public record EntidadBeneficiariaResponse(
    Long id,
    String razonSocial,
    UbicacionDTO ubicacion,
    DireccionDTO direccion,
    String telefono,
    List<RepresentanteDTO> representantes
) {
}
