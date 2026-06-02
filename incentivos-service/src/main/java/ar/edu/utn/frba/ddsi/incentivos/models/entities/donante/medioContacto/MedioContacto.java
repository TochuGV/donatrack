package ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.TipoMedioContacto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MedioContacto {
  private String valor;
  private TipoMedioContacto tipo;
}
