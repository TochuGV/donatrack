package ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@EqualsAndHashCode
public class DestinatarioId implements Serializable {

  @Enumerated(EnumType.STRING)
  @Column(name = "tipoDestinatario", nullable = false, length = 25)
  private TipoDestinatario tipoDestinatario;

  @Column(name = "id", nullable = false)
  private Long id;

  public DestinatarioId(TipoDestinatario tipoDestinatario, Long id) {
    this.tipoDestinatario = tipoDestinatario;
    this.id = id;
  }
}