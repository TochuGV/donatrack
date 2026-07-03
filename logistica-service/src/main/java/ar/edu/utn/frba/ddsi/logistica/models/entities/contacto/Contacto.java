package ar.edu.utn.frba.ddsi.logistica.models.entities.contacto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@RequiredArgsConstructor
@Setter
public class Contacto {
  private String alias;
  private MedioContacto medioContacto;
}
