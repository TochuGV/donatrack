package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.EstadoEntrega;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
public class Ruta {
  private Long id;
  private List<Parada> paradas = new ArrayList<>();
  private List<RegistroEstadoRuta> historialEstadosRuta = new ArrayList<>();
  private Camion camionAsociado;
  private Medida distancia;
  private Integer duracionEnMinutos;
  private LocalDateTime tiempoInicioEstimado;
  private LocalDateTime tiempoFinalEstimado;
  private String enlaceSeguimiento;

  public Ruta (List<Parada> paradas, Camion camionAsociado, Medida distancia, Integer duracionEnMinutos, LocalDateTime tiempoInicioEstimado, LocalDateTime tiempoFinalEstimado){
    this.paradas = paradas;
    this.historialEstadosRuta.add(new RegistroEstadoRuta(EstadoRuta.PENDIENTE));
    this.camionAsociado = camionAsociado;
    this.distancia = distancia;
    this.duracionEnMinutos = duracionEnMinutos;
    this.tiempoInicioEstimado = tiempoInicioEstimado;
    this.tiempoFinalEstimado = tiempoFinalEstimado;
  }
  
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

  public List<RegistroEstadoRuta> obtenerHistorialEstadosRuta() {
    return Collections.unmodifiableList(this.historialEstadosRuta);
  }

  public RegistroEstadoRuta estadoActual() {
    return this.historialEstadosRuta.getLast();
  }

  public void cambiarEstado(EstadoRuta nuevoEstado) {
    if (!this.estadoActual().getEstadoRuta().puedeTransicionarA(nuevoEstado))
      throw new BusinessException("Transición inválida: No es posible pasar desde " + estadoActual().getEstadoRuta().name() + " a " + nuevoEstado.name());
    this.estadoActual().setFechaFin(LocalDateTime.now());
    historialEstadosRuta.add(new RegistroEstadoRuta(nuevoEstado));
  }
}
