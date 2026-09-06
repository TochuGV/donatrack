package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity("requestIdRuta")
public class RequestIdRuta {
  @Id
  private String id;
  private boolean pendiente;
  private LocalDateTime fechaConsulta;
  private LocalDateTime fechaRealizacion;
  
  public RequestIdRuta(String requestId) {
    this.id = requestId;
    this.pendiente = true;
    this.fechaConsulta = LocalDateTime.now();
    this.fechaRealizacion = null;
  }
  
  public void realizada() {
    this.pendiente = false;
    this.fechaRealizacion = LocalDateTime.now();
  }
}
