package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

public record EntregaNoSatisfactoriaAdminEvent(
  Long id,
  //String alias, // FIXME: ??
  //MedioContactoEvent medioContacto, // FIXME: ??
  //List<DonacionEvent> donaciones, // FIXME: ??
  String motivo
) {}
