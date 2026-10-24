package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;


import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.FotoDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record EntidadBeneficiariaCreateRequest(
    @NotBlank(message = "Se debe especificar la razon social")
    String razonSocial,
    //@NotBlank(message = "Se debe especificar una descripcion")
    String descripcion,
    @NotNull(message = "Se debe indicar la direccion de la entidad")
    @Valid
    DireccionDTO direccion,
    @NotBlank(message = "Se debe especificar el telefono")
    String telefono,
    FotoDTO foto,
    @NotNull(message = "Se debe especificar una lista de representantes")
    @Valid
    List<RepresentanteDTO> representantes
) { }