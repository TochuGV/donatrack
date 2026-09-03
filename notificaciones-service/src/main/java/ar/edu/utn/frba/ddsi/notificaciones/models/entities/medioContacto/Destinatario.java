package ar.edu.utn.frba.ddsi.notificaciones.models.entities.medioContacto;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "alias", columnDefinition = "VARCHAR(50)", nullable = false)
  private String alias;

  @Embedded
  private MedioContacto medioContacto;

  public Destinatario(String alias, MedioContacto medioContacto) {
    this.alias = alias;
    this.medioContacto = medioContacto;
  }
}
