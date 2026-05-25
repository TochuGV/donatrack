package ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Direccion {
  private String pais; // Pais
  private String provincia; // Provincia
  private String ciudad; // Ciudad
  private String calle; // Calle
  private Integer altura;
  private Integer piso;
  private String departamento;
  private String codigoPostal;
}
