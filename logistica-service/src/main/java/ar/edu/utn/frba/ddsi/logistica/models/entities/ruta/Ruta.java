package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Setter
@Getter
public class Ruta {
  private Long id;
  private List<Parada> paradas;
  private boolean completada = false;
  private Camion camionAsociado;
  private Medida distancia;
  private Integer duracionEnMinutos;
  private LocalDateTime tiempoInicioEstimado;
  private LocalDateTime tiempoFinalEstimado;

  public Ruta (List<Parada> paradas, Camion camionAsociado, Medida distancia, Integer duracionEnMinutos, LocalDateTime tiempoInicioEstimado, LocalDateTime tiempoFinalEstimado){
    this.paradas = paradas;
    this.camionAsociado = camionAsociado;
    this.distancia = distancia;
    this.duracionEnMinutos = duracionEnMinutos;
    this.tiempoInicioEstimado = tiempoInicioEstimado;
    this.tiempoFinalEstimado = tiempoFinalEstimado;
  }
  public Parada obtenerParadaActual() {
    return null; // TODO: Completar
  }
}
