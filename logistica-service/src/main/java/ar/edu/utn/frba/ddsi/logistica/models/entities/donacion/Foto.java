package ar.edu.utn.frba.ddsi.logistica.models.entities.donacion;

import dev.morphia.annotations.Entity;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Getter
@Entity
public class Foto {
  private String url;
  private String descripcion;
}
