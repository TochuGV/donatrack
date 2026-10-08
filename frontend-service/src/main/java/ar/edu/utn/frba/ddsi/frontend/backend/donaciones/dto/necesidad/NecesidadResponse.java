package ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.necesidad;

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
