package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaJuridica;

import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria.RepresentanteDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaDonante.DocumentoDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.personaDonante.MedioContactoDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record PersonaJuridicaCreateRequest(
    @NotBlank(message = "Se debe especificar la razon social")
    String razonSocial,
    @NotNull(message = "Se debe especificar el documento")
    @Valid
    DocumentoDTO documento,
    @NotBlank(message = "Se debe especificar el tipo de persona juridica")
    @Pattern(regexp = "^(GUBERNAMENTAL|ONG|EMPRESA|INSTITUCION|OTRO)$",
      message = "El tipo de persona juridica enviado no es válido")
    String tipo,
    @NotNull(message = "Se debe especificar el rubro")
    @Valid
    RubroDTO rubro,
    @NotNull(message = "Se debe especificar los contactos")
    @Valid
    List<MedioContactoDTO> contactos,
    @NotNull(message = "Se debe especificar los representantes")
    @Valid
    List<RepresentanteDTO> representantes,
    @NotNull(message = "Se debe especificar la direccion")
    @Valid
    DireccionDTO direccion
) {}