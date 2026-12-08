package ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Embeddable
public class MedioContacto {
  @Enumerated (EnumType.STRING)
  @Column(name="tipoMedioContacto", nullable = false)
  private TipoMedioContacto tipo;

  @Column(name="valorMedioContacto", nullable = false)
  private String valor;

  public MedioContacto(TipoMedioContacto tipo, String valor) {
    this.tipo = tipo;
    this.valor = valor;
  }
}
