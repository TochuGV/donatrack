package ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Embeddable
public class MedioContacto {
  @Column(name = "valorMedioContacto", columnDefinition = "VARCHAR(100)", nullable = false)
  private String valor;
  @Enumerated(EnumType.STRING)
  @Column(name = "tipoMedioContacto", columnDefinition = "VARCHAR(8)", nullable = false)
  private TipoMedioContacto tipo;
}
