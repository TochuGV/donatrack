package ar.edu.utn.frba.ddsi.logistica.events.dto;

import ar.edu.utn.frba.ddsi.logistica.dto.direccion.UbicacionDTO;

public record UbicacionEvent(
  UbicacionDTO ubicacion,
  String patente
) {}
