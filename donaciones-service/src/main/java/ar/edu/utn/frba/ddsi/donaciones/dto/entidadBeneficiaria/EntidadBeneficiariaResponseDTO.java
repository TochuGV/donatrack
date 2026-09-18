package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.representante.Representante;

import java.util.List;

public record EntidadBeneficiariaResponseDTO(
    Long id,
    String razonSocial,
    UbicacionDTO ubicacion,
    DireccionDTO direccion,
    String telefono,
    List<RepresentanteDTO> representantes
) {
}
