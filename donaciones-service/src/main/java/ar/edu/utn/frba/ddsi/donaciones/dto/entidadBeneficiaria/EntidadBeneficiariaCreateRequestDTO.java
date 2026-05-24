package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;


import java.util.List;

public record EntidadBeneficiariaCreateRequestDTO(
    String razonSocial,
    DireccionDTO direccion,
    String telefono,
    List<RepresentanteDTO> representantes
) { }