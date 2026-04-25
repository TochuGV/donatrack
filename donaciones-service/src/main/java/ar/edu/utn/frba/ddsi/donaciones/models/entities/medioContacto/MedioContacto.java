package ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto;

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
  //private MedioContactoEstrategia medioContactoEstrategia;
}
