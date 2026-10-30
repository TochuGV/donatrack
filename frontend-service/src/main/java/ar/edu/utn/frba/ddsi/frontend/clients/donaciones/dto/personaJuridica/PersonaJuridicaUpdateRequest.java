package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaJuridica;

import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.personaDonante.MedioContactoDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record PersonaJuridicaUpdateRequest(
    @NotNull(message = "Se debe especificar la dirección")
    @Valid
    DireccionDTO direccion,
    @NotNull(message = "Se debe especificar el rubro")
    @Valid
    RubroDTO rubro,
    @NotEmpty(message = "Se debe especificar al menos un medio de contacto")
    @Valid
    List<MedioContactoDTO> contactos,
    @NotNull(message = "Se debe especificar la lista de representantes")
    @Valid
    List<RepresentanteDTO> representantes,
    String tipoOrganizacion
) {
}
