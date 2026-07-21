package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record EntregaNoSatisfactoriaAdminEvent(
  EntregaEvent entrega,
  //DestinatarioEvent destinatario, // FIXME: ??
  //List<DonacionEvent> donaciones, // FIXME: ??
  String motivo
) {}
