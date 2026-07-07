package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

import java.util.List;

public record EntregaExitosaDonanteEvent(
  Long id,
  String alias,
  MedioContactoEvent medioContacto,
  List<DonacionEvent> donaciones,
  ComprobanteEntregaEvent comprobante,
  String entidadBeneficiaria // Razón social de la entidad beneficiaria.
) {}
