package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.PollingResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import java.util.List;

public interface GeneradorRutasAPI {
  String generarRutas(List<EntregaDTO> entregas, List<Camion> camiones);
  PollingResponse consultarEstadoPlanificacion(String requestId);
}