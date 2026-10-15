package ar.edu.utn.frba.ddsi.frontend.users.entidades.dto;

import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;

public record RegistroResultado(
    EntidadBeneficiariaResponse entidad,
    String username,
    String contraseniaProvisoria,
    String medioContactoTipo,
    String medioContactoValor
) {
}
