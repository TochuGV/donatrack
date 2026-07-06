package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record EntregaNoSatisfactoriaAdminEvent(
  Long id,
  String alias, // FIXME: ??
  MedioContactoEvent medioContacto, // FIXME: ??
  List<DonacionEvent> donaciones,
  String motivo
) {}
