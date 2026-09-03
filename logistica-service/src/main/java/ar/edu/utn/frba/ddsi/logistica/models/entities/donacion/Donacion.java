package ar.edu.utn.frba.ddsi.logistica.models.entities.donacion;

import ar.edu.utn.frba.ddsi.logistica.models.entities.contacto.Contacto;
import ar.edu.utn.frba.ddsi.logistica.models.entities.medida.Medida;
import dev.morphia.annotations.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Entity
public class Donacion {
  private Long id;
  private Contacto donante;
  private Contacto entidadBeneficiaria;
  private Medida peso;
  private Medida volumen;
  @Setter
  private Foto foto;

  public Donacion(Long id, Contacto donante, Contacto entidadBeneficiaria, Medida peso, Medida volumen) {
    this.id = id;
    this.donante = donante;
    this.entidadBeneficiaria = entidadBeneficiaria;
    this.peso = peso;
    this.volumen = volumen;
  }
}
