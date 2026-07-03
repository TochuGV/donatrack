package ar.edu.utn.frba.ddsi.logistica.models.entities.donacion;

import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.Contacto;
import lombok.Getter;
import lombok.Setter;

@Getter
public class Donacion {
  private Contacto donante;
  private Contacto entidadBeneficiaria;
  @Setter
  private Foto foto;

  public Donacion(Contacto donante, Contacto entidadBeneficiaria) {
    this.donante = donante;
    this.entidadBeneficiaria = entidadBeneficiaria;
  }

}
