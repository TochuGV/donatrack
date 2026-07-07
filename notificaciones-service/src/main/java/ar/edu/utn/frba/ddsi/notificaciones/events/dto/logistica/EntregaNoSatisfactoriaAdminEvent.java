package ar.edu.utn.frba.ddsi.notificaciones.events.dto.logistica;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EntregaNoSatisfactoriaAdminEvent(
  EntregaEvent entrega,
  //String alias, // FIXME: ??
  //MedioContactoEvent medioContacto, // FIXME: ??
  //List<DonacionEvent> donaciones, // FIXME: ??
  String motivo
) {}
