package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record EntregaNoSatisfactoriaEntidadBeneficiariaEvent(
  Long id,
  String alias,
  MedioContactoEvent medioContacto,
  List<DonacionEvent> donaciones,
  String motivo
) {}
