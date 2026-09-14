package ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter
@Setter
@Entity
@Table(name="Destinatario")
public class Destinatario {
  @EmbeddedId
  private DestinatarioId id;

  @Column(name = "alias", columnDefinition = "VARCHAR(50)", nullable = false)
  private String alias;

  @Embedded
  private MedioContacto medioContacto;

  public Destinatario(TipoDestinatario tipoDestinatario, Long id, String alias, MedioContacto medioContacto) {
    this.id = new DestinatarioId(tipoDestinatario, id);
    this.alias = alias;
    this.medioContacto = medioContacto;
  }
}
