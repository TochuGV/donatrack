package ar.edu.utn.frba.ddsi.logistica.models.entities.camion;

import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Camion {
  private Long id;
  private String patente;
  private Medida capacidadEnVolumen;
  private Medida altura;
  private Medida capacidadDeCarga;
  private boolean disponible;
  private Chofer chofer;

  public Camion(String patente, Medida capacidadEnVolumen, Medida altura, Medida capacidadDeCarga, Chofer chofer){
    this.patente = patente;
    this.capacidadEnVolumen = capacidadEnVolumen;
    this.altura = altura;
    this.capacidadDeCarga = capacidadDeCarga;
    this.disponible = true;
    this.chofer = chofer;
  }
}
