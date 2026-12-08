package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record EntregaNoSatisfactoriaAdminEvent(
  EntregaEvent entrega,
  List<DonacionEvent> donaciones,
  String entidadBeneficiaria,
  String motivo,
  String enlaceGestion
) {}
