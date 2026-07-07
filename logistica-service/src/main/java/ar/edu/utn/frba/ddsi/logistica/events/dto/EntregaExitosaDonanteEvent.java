package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record EntregaExitosaDonanteEvent(
  EntregaEvent entrega,
  String alias,
  MedioContactoEvent medioContacto,
  List<DonacionEvent> donaciones,
  ComprobanteEntregaEvent comprobante,
  String entidadBeneficiaria // Razón social de la entidad beneficiaria.
) {}
