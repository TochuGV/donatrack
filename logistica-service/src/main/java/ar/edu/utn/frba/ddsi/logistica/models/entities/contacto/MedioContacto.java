package ar.edu.utn.frba.ddsi.logistica.models.entities.contacto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@AllArgsConstructor
@Setter
public class MedioContacto {
  private TipoMedioContacto tipo;
  private String valor;
}
