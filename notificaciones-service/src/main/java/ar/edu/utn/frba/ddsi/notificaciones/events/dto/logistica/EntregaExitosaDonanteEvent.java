package ar.edu.utn.frba.ddsi.notificaciones.events.dto.logistica;

import ar.edu.utn.frba.ddsi.notificaciones.events.dto.MedioContactoEvent;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EntregaExitosaDonanteEvent(
  EntregaEvent entrega,
  String alias,
  MedioContactoEvent medioContacto,
  List<DonacionEvent> donaciones,
  ComprobanteEntregaEvent comprobante,
  String entidadBeneficiaria // Razón social de la entidad beneficiaria.
) {}
