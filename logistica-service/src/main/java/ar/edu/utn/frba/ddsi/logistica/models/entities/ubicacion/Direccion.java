package ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion;

import lombok.AllArgsConstructor;
import lombok.Getter;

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