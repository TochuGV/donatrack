package ar.edu.utn.frba.ddsi.logistica.events.dto;

public record EntregaExitosaEntidadBeneficiariaEvent(
  Long id,
  String alias,
  MedioContactoEvent medioContacto,
  DonacionEvent donacion,
  ComprobanteEntregaEvent comprobante,
  String donante // Nombre del donante.
) {
}
