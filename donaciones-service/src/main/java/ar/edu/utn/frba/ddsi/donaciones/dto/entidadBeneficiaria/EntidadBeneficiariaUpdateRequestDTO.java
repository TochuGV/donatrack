package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;

import java.util.List;

public record EntidadBeneficiariaUpdateRequestDTO(
    String razonSocial,
    DireccionDTO direccion,
    String telefono,
    List<RepresentanteDTO> representantes
) {}