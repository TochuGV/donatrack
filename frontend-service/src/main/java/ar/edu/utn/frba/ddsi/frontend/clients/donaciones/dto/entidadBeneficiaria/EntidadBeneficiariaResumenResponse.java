package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.entidadBeneficiaria;

public record EntidadBeneficiariaResumenResponse(
    Long id,
    String razonSocial,
    DireccionDTO direccion,
    UbicacionDTO ubicacion
) {
}
