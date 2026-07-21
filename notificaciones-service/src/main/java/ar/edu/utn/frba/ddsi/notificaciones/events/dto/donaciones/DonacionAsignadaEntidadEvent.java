package ar.edu.utn.frba.ddsi.notificaciones.events.dto.donaciones;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.DestinatarioEvent;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DonacionAsignadaEntidadEvent(
  DestinatarioEvent destinatario,
  String descripcionNecesidad
) {}
