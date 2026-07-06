package ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode
public class Ubicacion {
  private Double latitud;
  private Double longitud;
}
