package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;

public record EntidadBeneficiariaResumenResponse(
    Long id,
    String razonSocial,
    DireccionDTO direccion,
    UbicacionDTO ubicacion
) {
}
