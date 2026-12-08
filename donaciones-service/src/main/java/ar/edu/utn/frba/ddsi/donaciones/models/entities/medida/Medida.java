package ar.edu.utn.frba.ddsi.donaciones.models.entities.medida;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;


@Data
@Embeddable
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor //Lo necesito para un metodo en bien para instanciar uno
public class Medida {
  @Getter
  @Column(name="valorMedida",  columnDefinition = "DOUBLE")
  private Double valor;
  @Enumerated(EnumType.STRING)
  @Column(name = "unidad", columnDefinition = "VARCHAR(25)",nullable = false)
  private Unidad unidad;
}
