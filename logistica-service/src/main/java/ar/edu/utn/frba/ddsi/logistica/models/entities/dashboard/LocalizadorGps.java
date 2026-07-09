package ar.edu.utn.frba.ddsi.logistica.models.entities.dashboard;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import org.springframework.stereotype.Component;

@Component
public interface LocalizadorGps {
  Ubicacion consultarUbicacion(Ubicacion ubicacion);
}
