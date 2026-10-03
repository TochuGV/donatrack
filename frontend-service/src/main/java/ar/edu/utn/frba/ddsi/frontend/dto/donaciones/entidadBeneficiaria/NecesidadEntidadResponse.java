package ar.edu.utn.frba.ddsi.frontend.dto.donaciones.entidadBeneficiaria;


public record NecesidadEntidadResponse(
    Integer cantidadObjetivo,
    SubcategoriaEntidadDTO subcategoria,
    String descripcion,
    String periodo
) {
}
