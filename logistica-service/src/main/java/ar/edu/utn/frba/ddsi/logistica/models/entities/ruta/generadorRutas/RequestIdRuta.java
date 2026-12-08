package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas;

import ar.edu.utn.frba.ddsi.logistica.exceptions.BusinessException;
import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity("requestIdRuta")
public class RequestIdRuta {
  @Id
  private String id;
  private List<RegistroEstadoRequestRuta> historialEstadosRequestRuta  = new ArrayList<>();
  
  public RequestIdRuta(String requestId) {
    this.id = requestId;
    this.historialEstadosRequestRuta.add(new RegistroEstadoRequestRuta(EstadoRequestIdRuta.PENDIENTE, LocalDateTime.now()));
  }

  public RegistroEstadoRequestRuta estadoActual() {
    return this.getHistorialEstadosRequestRuta().getLast();
  }

  public void cambiarEstado(EstadoRequestIdRuta nuevoEstado) {
    if (!this.estadoActual().getEstadoRequestIdRuta().puedeTransicionarA(nuevoEstado))
      throw new BusinessException("Transición inválida: No es posible pasar desde " + estadoActual().getEstadoRequestIdRuta().name() + " a " + nuevoEstado.name());
    historialEstadosRequestRuta.add(new RegistroEstadoRequestRuta(nuevoEstado, LocalDateTime.now()));
  }

  public Boolean isPendiente(){
    return this.estadoActual().getEstadoRequestIdRuta().equals(EstadoRequestIdRuta.PENDIENTE);
  }
}
