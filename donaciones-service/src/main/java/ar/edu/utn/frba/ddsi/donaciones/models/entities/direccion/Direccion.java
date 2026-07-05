package ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@Getter
public class Direccion {
  private Ubicacion ubicacion;
  private String calle;
  private Integer altura;
  private String ciudad;
  private String provincia;
  private String pais;
}