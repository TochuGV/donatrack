package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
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
  public void registrarWebhookAlArrancar() {
    this.generadorRutasAPIConnector.registrarWebhookAlArrancar();
  }

  @Override
  public void actualizarWebhookAlArrancar() {
    this.generadorRutasAPIConnector.actualizarWebhookAlArrancar();
  }

  @Override
  public void generarRutas(List<EntregaDTO> entregas, List<Camion> camiones) {
    this.generadorRutasAPIConnector.generarRutas(entregas, camiones);
  }

}
