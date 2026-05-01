package ar.edu.utn.frba.ddsi.donaciones.utils;

public record ClaveAgrupacion(
    Long idSubcategoria,
    String claveDeCondicion
) {
}

// Hay que pasar la subcategoria? Contradiccion con el diagrama. By Dante