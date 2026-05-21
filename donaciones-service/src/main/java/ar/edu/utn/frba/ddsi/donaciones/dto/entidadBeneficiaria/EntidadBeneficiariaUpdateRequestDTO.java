package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion.Direccion;
import java.util.List;

public record EntidadBeneficiariaUpdateRequestDTO(
    String razonSocial,
    Direccion direccion,
    String telefono,
    List<RepresentanteDTO> representantes
) {
}

