package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

public record SubCategoriaDTO(
    String nombre,
    CategoriaDTO categoria,
    Long subCategoriaId
) {
}
