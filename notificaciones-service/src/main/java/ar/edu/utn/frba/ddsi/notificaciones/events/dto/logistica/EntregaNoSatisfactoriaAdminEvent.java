package ar.edu.utn.frba.ddsi.notificaciones.events.dto.logistica;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.DestinatarioEvent;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EntregaNoSatisfactoriaAdminEvent(
  EntregaEvent entrega,
  //DestinatarioEvent destinatario, // FIXME: ??
  //List<DonacionEvent> donaciones, // FIXME: ??
  String motivo
) {}
