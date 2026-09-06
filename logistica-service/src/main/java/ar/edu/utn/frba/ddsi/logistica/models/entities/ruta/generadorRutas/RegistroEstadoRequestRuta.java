package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta.generadorRutas;

import dev.morphia.annotations.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import java.time.LocalDateTime;

@AllArgsConstructor
@Getter
@Entity
public class RegistroEstadoRequestRuta {
  private EstadoRequestIdRuta estadoRequestIdRuta;
  private LocalDateTime fecha;
}
