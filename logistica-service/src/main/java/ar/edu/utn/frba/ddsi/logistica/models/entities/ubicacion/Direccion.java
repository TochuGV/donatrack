package ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion;

import dev.morphia.annotations.Entity;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Getter
@Entity
public class Direccion {
  private Ubicacion ubicacion;
  private String calle;
  private Integer altura;
  private String ciudad;
  private String provincia;
  private String pais;
}