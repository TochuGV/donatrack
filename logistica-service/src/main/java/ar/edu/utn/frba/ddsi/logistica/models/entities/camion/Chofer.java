package ar.edu.utn.frba.ddsi.logistica.models.entities.camion;

import dev.morphia.annotations.Entity;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Getter
@Entity
public class Chofer {
  private String nombre;
  private String apellido;
}
