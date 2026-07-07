package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record EntregaNoSatisfactoriaAdminEvent(
  EntregaEvent entrega,
  //String alias, // FIXME: ??
  //MedioContactoEvent medioContacto, // FIXME: ??
  //List<DonacionEvent> donaciones, // FIXME: ??
  String motivo
) {}
