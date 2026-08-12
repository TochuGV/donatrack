package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.PollingResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.generacionRutasAPI.RoutingResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@ConditionalOnProperty(name = "rest-routing.proveedor", havingValue = "apiddsi")
public class GeneradorRutasAPIAdapter implements GeneradorRutasAPI{
  private final GeneradorRutasAPIConnector generadorRutasAPIConnector;

  public GeneradorRutasAPIAdapter(GeneradorRutasAPIConnector generadorRutasAPIConnector) {
    this.generadorRutasAPIConnector = generadorRutasAPIConnector;
  }


  @Override
  public String generarRutas(List<EntregaDTO> entregas, List<Camion> camiones) {
    return this.generadorRutasAPIConnector.generarRutas(entregas, camiones);
  }

  @Override
  public PollingResponse consultarEstadoPlanificacion(String requestId){
    return this.generadorRutasAPIConnector.consultarEstadoPlanificacion(requestId);
  }
}
