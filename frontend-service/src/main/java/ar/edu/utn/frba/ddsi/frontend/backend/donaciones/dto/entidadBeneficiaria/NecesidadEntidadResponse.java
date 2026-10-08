package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.entidadBeneficiaria;


public record NecesidadEntidadResponse(
    Integer cantidadObjetivo,
    SubcategoriaEntidadDTO subcategoria,
    String descripcion,
    String periodo
) {
}
