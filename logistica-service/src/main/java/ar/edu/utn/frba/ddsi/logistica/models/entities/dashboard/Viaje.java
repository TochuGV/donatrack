package ar.edu.utn.frba.ddsi.logistica.models.entities.dashboard;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.Ruta;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import lombok.Getter;
import java.time.LocalDateTime;

@Getter
public class Viaje {
  private Ruta ruta;
  private Ubicacion ubicacion;
  private LocalDateTime fechaUltimaActualizacion;

  public Viaje(Ruta ruta, Ubicacion ubicacionInicial) {
    this.ruta = ruta;
    this.ubicacion = ubicacionInicial;
    this.fechaUltimaActualizacion = LocalDateTime.now();
  }

  public void actualizarUbicacion(Ubicacion ubicacion) {}

  public Double calcularPorcentajeAvance() {
    return null;
  }

  public Camion obtenerCamion() {
    return null;
  }
}
