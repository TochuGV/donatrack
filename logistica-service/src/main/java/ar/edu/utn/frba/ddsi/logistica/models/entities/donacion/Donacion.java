package ar.edu.utn.frba.ddsi.logistica.models.entities.donacion;

import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
@Getter
public class Donacion {
  private Long id;
  private Contacto donante;
  private Contacto entidadBeneficiaria;
  private Medida peso;
  private Medida volumen;
  @Setter
  private Foto foto;

  public Donacion(Contacto donante, Contacto entidadBeneficiaria, Medida peso, Medida volumen) {
    this.donante = donante;
    this.entidadBeneficiaria = entidadBeneficiaria;
    this.peso = peso;
    this.volumen = volumen;
  }

}
