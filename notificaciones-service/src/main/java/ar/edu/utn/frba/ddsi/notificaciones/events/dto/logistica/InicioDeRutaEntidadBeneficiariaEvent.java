package ar.edu.utn.frba.ddsi.notificaciones.events.dto.logistica;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.DestinatarioEvent;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record InicioDeRutaEntidadBeneficiariaEvent(
  DestinatarioEvent destinatario,
  List<DonacionEvent> donaciones,
  String enlaceSeguimiento
) {}
