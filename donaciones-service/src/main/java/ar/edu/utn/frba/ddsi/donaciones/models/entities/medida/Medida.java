package ar.edu.utn.frba.ddsi.donaciones.models.entities.medida;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

@Data
@AllArgsConstructor
public class Medida {
  @Getter
  private Double valor;
  private Unidad unidad;
}
