package ar.edu.utn.frba.ddsi.donaciones.models.entities.representante;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto.MedioContacto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Representante {
  private String nombre;
  private String apellido;
  private MedioContacto medioContacto;
}
