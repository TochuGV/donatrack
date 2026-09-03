package ar.edu.utn.frba.ddsi.donaciones.models.entities.medioContacto;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "MedioContacto")
@AllArgsConstructor
public class MedioContacto {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "valor", columnDefinition = "VARCHAR(50)", nullable = false)
  private String valor;

  @Enumerated(EnumType.STRING)
  @Column(name = "tipo", columnDefinition = "VARCHAR(10)",nullable = false)
  private TipoMedioContacto tipo;

  @Column(name = "esPreferido", columnDefinition = "BOOLEAN")
  private boolean esPreferido = false;

  public MedioContacto(String valor, TipoMedioContacto tipo, boolean esPreferido) {
    this.valor = valor;
    this.tipo = tipo;
    this.esPreferido = esPreferido;
  }
  public MedioContacto(String valor, TipoMedioContacto tipo) {
    this.valor = valor;
    this.tipo = tipo;
  }

}
