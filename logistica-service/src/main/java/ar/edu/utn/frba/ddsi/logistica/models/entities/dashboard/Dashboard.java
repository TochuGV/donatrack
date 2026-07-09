package ar.edu.utn.frba.ddsi.logistica.models.entities.dashboard;

import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class Dashboard {
  private LocalizadorGps localizadorGps;

  public Ubicacion actualizarUbicacion(Viaje viaje) {
    return null;
  }

  public Viaje inciarViaje(Ruta ruta) {
    return null;
  }

  public Ubicacion consultarUbicacion(Viaje viaje) {
    return null;
  }

  public Double consultarAvanceViaje(Viaje viaje) {
    return null;
  }
}
