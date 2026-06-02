package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;


public record NecesidadCreateRequestDTO(
    Long entidadId,
    Long subcategoriaId,
    Integer cantidadObjetivo,
    String descripcion,
    String periodo
) {
}