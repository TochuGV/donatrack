package ar.edu.utn.frba.ddsi.logistica.events.dto;

public record EntregaExitosaDonanteEvent(
  Long id,
  String alias,
  MedioContactoEvent medioContacto,
  DonacionEvent donacion,
  ComprobanteEntregaEvent comprobante,
  String entidadBeneficiaria // Razón social de la entidad beneficiaria.
) {}
