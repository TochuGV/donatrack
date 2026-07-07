package ar.edu.utn.frba.ddsi.logistica.events.dto;

import java.util.List;

public record EntregaExitosaEntidadBeneficiariaEvent(
  EntregaEvent entrega,
  String alias,
  MedioContactoEvent medioContacto,
  List<DonacionEvent> donaciones,
  ComprobanteEntregaEvent comprobante,
  String donante // Nombre del donante.
) {}
