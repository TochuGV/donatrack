package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import dev.morphia.annotations.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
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
