package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class Ruta {
  private List<Parada> paradas = new ArrayList<>();
  private boolean completada;
  private Camion camionAsociado;
  private Medida distancia;
  private Integer duracionEnMinutos;
  private LocalDateTime tiempoInicioEstimado;
  private LocalDateTime tiempoFinalEstimado;
  private String enlaceSeguimiento;

  public List<Parada> obtenerParadas() {
    return Collections.unmodifiableList(this.paradas);
  }

  public Parada obtenerParadaActual() {
    return this.paradas.stream()
      .filter(parada -> {
        EstadoEntrega estado = parada.getEntregaAsociada().estadoActual().getEstadoEntrega();
        return estado != EstadoEntrega.ENTREGADA && estado != EstadoEntrega.NO_RECIBIDA;
      }).findFirst().orElse(null);
  }
}
