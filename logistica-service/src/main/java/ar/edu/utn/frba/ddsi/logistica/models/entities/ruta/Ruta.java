package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;

import java.time.LocalDateTime;
import java.util.List;

public class Ruta {
  private List<Parada> paradas;
  private boolean completada;
  private Camion camionAsociada;
  private Medida distancia;
  private Integer duracionEnMinutos;
  private LocalDateTime tiempoInicioEstimado;
  private LocalDateTime tiempoFinalEstimado;

  public Parada obtenerParadaActual() {
    return null; // TODO: Completar
  }
}
