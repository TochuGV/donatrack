package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

public record SubcategoriaDTO(
    String nombre,
    CategoriaDTO categoria,
    String unidadDePeso
) {}