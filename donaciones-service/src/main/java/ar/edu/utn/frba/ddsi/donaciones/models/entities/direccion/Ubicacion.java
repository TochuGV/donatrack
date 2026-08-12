package ar.edu.utn.frba.ddsi.donaciones.models.entities.direccion;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Ubicacion {
  private Double latitud;
  private Double longitud;
}