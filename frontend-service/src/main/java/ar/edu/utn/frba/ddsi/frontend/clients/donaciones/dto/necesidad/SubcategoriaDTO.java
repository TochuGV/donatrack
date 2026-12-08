package ar.edu.utn.frba.ddsi.frontend.clients.donaciones.dto.necesidad;

public record SubcategoriaDTO(
    String nombre,
    CategoriaDTO categoria,
    String unidadDePeso
) {}