package ar.edu.utn.frba.ddsi.notificaciones.events.dto.incentivos;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.DestinatarioEvent;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record MisionCumplidaEvent(
  DestinatarioEvent destinatario,
  String nombreMision
) {}