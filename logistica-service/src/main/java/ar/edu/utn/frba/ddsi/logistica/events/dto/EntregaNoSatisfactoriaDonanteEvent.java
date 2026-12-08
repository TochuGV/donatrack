package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record EntregaNoSatisfactoriaDonanteEvent(
  EntregaEvent entrega,
  DestinatarioEvent destinatario,
  List<DonacionEvent> donaciones,
  String entidadBeneficiaria,
  String motivo
) {}
