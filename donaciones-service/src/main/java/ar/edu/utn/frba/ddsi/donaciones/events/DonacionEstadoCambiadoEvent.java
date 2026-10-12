package ar.edu.utn.frba.ddsi.donaciones.events;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;

public record DonacionEstadoCambiadoEvent(
    Long donacionId,
    EstadoDonacion nuevoEstado
) {}
