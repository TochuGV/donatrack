package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
public class RegistroEstadoRuta {
  private EstadoRuta estadoRuta;
  private LocalDateTime fechaInicio;
  @Setter
  private LocalDateTime fechaFin;

  public RegistroEstadoRuta(EstadoRuta estadoRuta) {
    this.estadoRuta = estadoRuta;
    this.fechaInicio = LocalDateTime.now();
  }
}
