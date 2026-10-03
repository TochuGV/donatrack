package ar.edu.utn.frba.ddsi.frontend.dto.donaciones.necesidad;

public record NecesidadResponse(
    Long id,
    Integer cantidadObjetivo,
    Integer cantidadProgreso,
    SubcategoriaDTO subcategoria,
    String descripcion,
    String periodo,
    EntidadBeneficiariaDTO entidad
) {
}
