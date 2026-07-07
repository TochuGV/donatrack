package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

import java.util.List;

public record EntregaNoSatisfactoriaEntidadBeneficiariaEvent(
  Long id,
  String alias,
  MedioContactoEvent medioContacto,
  List<DonacionEvent> donaciones,
  String motivo
) {}
