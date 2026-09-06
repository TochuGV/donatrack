package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas.RequestIdRuta;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Reference;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity("ruta")
public class Ruta {
  @Id
  private ObjectId id;
  private List<Parada> paradas = new ArrayList<>();
  private final List<RegistroEstadoRuta> historialEstadosRuta = new ArrayList<>();
  @Reference(idOnly = true)
  private Camion camionAsociado; // TODO: No queda mejor 'camion' solo?
  private Medida distancia;
  private Integer duracionEnMinutos;
  private LocalDateTime tiempoInicioEstimado;
  private LocalDateTime tiempoFinalEstimado;
  private String enlaceSeguimiento;
  @Reference(idOnly = true)
  private RequestIdRuta requestIdRuta;

  public Ruta (List<Parada> paradas, Camion camionAsociado, Medida distancia, Integer duracionEnMinutos, LocalDateTime tiempoInicioEstimado, LocalDateTime tiempoFinalEstimado, RequestIdRuta requestIdRuta){
    this.paradas = paradas;
    this.historialEstadosRuta.add(new RegistroEstadoRuta(EstadoRuta.PENDIENTE));
    this.camionAsociado = camionAsociado;
    this.distancia = distancia;
    this.duracionEnMinutos = duracionEnMinutos;
    this.tiempoInicioEstimado = tiempoInicioEstimado;
    this.tiempoFinalEstimado = tiempoFinalEstimado;
    this.requestIdRuta = requestIdRuta;
  }
  
  public List<Parada> obtenerParadas() {
    return Collections.unmodifiableList(this.paradas);
  }

  public List<RegistroEstadoRuta> obtenerHistorialEstadosRuta() {
    return Collections.unmodifiableList(this.historialEstadosRuta);
  }

  public RegistroEstadoRuta estadoActual() {
    return this.historialEstadosRuta.getLast();
  }

  public void cambiarEstado(EstadoRuta nuevoEstado) {
    if (!this.estadoActual().getEstadoRuta().puedeTransicionarA(nuevoEstado)) {
      throw new BusinessException("Transición inválida: No es posible pasar desde " + estadoActual().getEstadoRuta().name() + " a " + nuevoEstado.name());
    }
    this.estadoActual().setFechaFin(LocalDateTime.now());
    historialEstadosRuta.add(new RegistroEstadoRuta(nuevoEstado));
  }
}
