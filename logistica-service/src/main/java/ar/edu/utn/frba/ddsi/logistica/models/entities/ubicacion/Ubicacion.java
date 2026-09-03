package ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion;

import dev.morphia.annotations.Entity;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Getter
@EqualsAndHashCode
@Entity
public class Ubicacion {
  private Double latitud;
  private Double longitud;
}
