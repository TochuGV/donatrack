package ar.edu.utn.frba.ddsi.donaciones.dto.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Periodo;

public record NecesidadUpdateRequestDTO(
    String descripcion,
    String periodo,
    Integer cantidadObjetivo
) {}