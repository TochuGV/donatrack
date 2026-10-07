package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria;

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
