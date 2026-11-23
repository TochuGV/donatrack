package ar.edu.utn.frba.ddsi.notificaciones.events.dto.logistica;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EntregaNoSatisfactoriaAdminEvent(
  EntregaEvent entrega,
  List<DonacionEvent> donaciones,
  String entidadBeneficiaria,
  String motivo,
  String enlaceGestion
) {}
