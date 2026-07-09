package ar.edu.utn.frba.ddsi.logistica.models.entities.dashboard;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import org.springframework.stereotype.Component;

@Component
public class GoogleGpsAdapter implements LocalizadorGps {
  private final GoogleGpsConnector connector;

  public GoogleGpsAdapter (GoogleGpsConnector connector) {
    this.connector = connector;
  }
  public Ubicacion consultarUbicacion(Ubicacion ubicacion) {
    return null;
  }
}
