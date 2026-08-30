package ar.edu.utn.frba.ddsi.incentivos.models.entities.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Entity
@Table(name = "Progreso")
public class Progreso {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Setter
  @Column(name = "cantidadActual", nullable = false)
  private Integer cantidadActual;

  @ManyToOne
  @JoinColumn(name = "misionAsociadaId", nullable = false)
  private Mision misionAsociada;

  public Progreso(Mision misionAsociada) {
    this.cantidadActual = 0;
    this.misionAsociada = misionAsociada;
  }

  public boolean completado() {
    return this.cantidadActual >= misionAsociada.getCantidadObjetivo();
  }

  public Double obtenerPorcentajeProgreso() {
    return BigDecimal.valueOf((double) this.cantidadActual / misionAsociada.getCantidadObjetivo())
        .setScale(2, RoundingMode.HALF_UP)
        .doubleValue();
  }
}