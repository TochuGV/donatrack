package ar.edu.utn.frba.ddsi.frontend.web.entidades.dto;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.EntidadBeneficiariaResponse;

public record RegistroResultado(
    EntidadBeneficiariaResponse entidad,
    String username,
    String contraseniaProvisoria,
    String medioContactoTipo,
    String medioContactoValor
) {
}
