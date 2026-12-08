package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import java.time.LocalDate;

public record NecesidadResponse(
    Long id,
    Integer cantidadObjetivo,
    Integer cantidadProgreso,
    SubcategoriaDTO subcategoria,
    String descripcion,
    String periodo,
    EntidadBeneficiariaDTO entidad,
    LocalDate fechaVencimiento
) {
}
