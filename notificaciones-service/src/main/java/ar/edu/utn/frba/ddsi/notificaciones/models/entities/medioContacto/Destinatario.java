package ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class Destinatario {
  String alias;
  MedioContacto medioContacto;
}
