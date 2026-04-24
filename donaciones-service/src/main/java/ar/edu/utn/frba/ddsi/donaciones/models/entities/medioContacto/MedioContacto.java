package ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MedioContacto {
  private String valor;
  private MedioContactoEstrategia medioContactoEstrategia;
}
