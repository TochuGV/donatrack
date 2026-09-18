package ar.edu.utn.frba.ddsi.logistica.models.entities.contacto;

import dev.morphia.annotations.Entity;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Getter
@Setter
@Entity
public class Contacto {
  private TipoContacto tipoContacto;
  private Long contactoId;
  private String alias;
  private MedioContacto medioContacto;
}
