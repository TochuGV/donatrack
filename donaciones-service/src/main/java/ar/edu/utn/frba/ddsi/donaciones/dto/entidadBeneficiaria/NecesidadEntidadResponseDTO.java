package ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria;


public record NecesidadEntidadResponseDTO(
    Integer cantidadObjetivo,
    SubcategoriaEntidadDTO subcategoria,
    String descripcion,
    String periodo
) {
}
