package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

public record NecesidadRequestUpdate(
    Long necesidadId,
    Long entidadId,
    Boolean estaSatisfecha
) {
}
