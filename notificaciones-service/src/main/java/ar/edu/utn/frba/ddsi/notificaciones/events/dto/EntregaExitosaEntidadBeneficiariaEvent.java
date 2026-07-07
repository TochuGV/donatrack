package ar.edu.utn.frba.ddsi.notificaciones.events.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EntregaExitosaEntidadBeneficiariaEvent(
  EntregaEvent entrega,
  String alias,
  MedioContactoEvent medioContacto,
  List<DonacionEvent> donaciones,
  ComprobanteEntregaEvent comprobante,
  String donante // Nombre del donante.
) {}
