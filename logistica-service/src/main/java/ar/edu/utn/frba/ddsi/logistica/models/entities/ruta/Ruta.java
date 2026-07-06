package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
public class Ruta {
  private List<Parada> paradas;
  private boolean completada;
  private Camion camionAsociado;
  private Medida distancia;
  private Integer duracionEnMinutos;
  private LocalDateTime tiempoInicioEstimado;
  private LocalDateTime tiempoFinalEstimado;

  // TODO: Agregar método 'obtenerParadas'
  // TODO: Tiene sentido tener 'enlaceSeguimiento' como atributo?

  public Parada obtenerParadaActual() {
    return null; // TODO: Completar
  }
}
