package ar.edu.utn.frba.ddsi.logistica.models.entities.medida;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class Medida {
  private Double valor;
  private Unidad unidad;
}
