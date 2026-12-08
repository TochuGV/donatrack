package ar.edu.utn.frba.ddsi.logistica.dto.viaje;

import ar.edu.utn.frba.ddsi.logistica.dto.direccion.UbicacionDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RutaResponse;
import java.time.LocalDateTime;
import java.util.List;

public record ViajeResponse(
  String id,
  RutaResponse ruta,
  UbicacionDTO ubicacionActual,
  LocalDateTime fechaUltimaActualizacion,
  List<UbicacionDTO> ubicacionesParadas,
  boolean activo
) {}
