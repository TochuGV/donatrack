package ar.edu.utn.frba.ddsi.logistica.models.entities.medida;

import dev.morphia.annotations.Entity;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Getter
@Entity
public class Medida {
  private Double valor;
  private Unidad unidad;
}
