package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

public record NecesidadResponseDTO(
    Long id,
    Integer cantidadObjetivo,
    Integer cantidadProgreso,
    SubcategoriaDTO subcategoria,
    String descripcion,
    String periodo,
    EntidadBeneficiariaDTO entidad
) {
}
