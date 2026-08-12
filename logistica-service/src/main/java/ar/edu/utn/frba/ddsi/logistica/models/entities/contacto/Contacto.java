package ar.edu.utn.frba.ddsi.logistica.models.entities.contacto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@AllArgsConstructor
@Setter
public class Contacto {
  private String alias;
  private MedioContacto medioContacto;
}
