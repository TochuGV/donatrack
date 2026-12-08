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
  @Setter
  private Long idDonanteHumano;
  @Setter
  private Long idDonanteJuridico;
  private Long idEntidad;
  private Medida peso;
  private Medida volumen;
  @Setter
  private Foto foto;

  public Donacion(Long id, Contacto contactoDonante, Contacto contactoEntidadBeneficiaria,
                  Long idEntidad, Medida peso, Medida volumen) {
    this.id = id;
    this.donante = contactoDonante;
    this.entidadBeneficiaria = contactoEntidadBeneficiaria;
    this.idDonanteHumano = null;
    this.idDonanteJuridico = null;
    this.idEntidad = idEntidad;
    this.peso = peso;
    this.volumen = volumen;
  }


}
