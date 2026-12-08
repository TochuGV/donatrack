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
@Embeddable
public class Progreso {
  @Setter
  @Column(name = "cantidadActual", nullable = false)
  private Integer cantidadActual;

  @ManyToOne
  @JoinColumn(name = "misionAsociadaId")
  private Mision misionAsociada;

  public Progreso(Mision misionAsociada) {
    this.cantidadActual = 0;
    this.misionAsociada = misionAsociada;
  }

  public boolean completado() {
    if (this.misionAsociada == null) return false;
    return this.cantidadActual >= misionAsociada.getCantidadObjetivo();
  }

  public Double obtenerPorcentajeProgreso() {
    if (this.misionAsociada == null || this.misionAsociada.getCantidadObjetivo() <= 0) {
      return 0.0;
    }
    double porcentaje = Math.min(100.0, (double) this.cantidadActual * 100.0 / this.misionAsociada.getCantidadObjetivo());
    return BigDecimal.valueOf(porcentaje)
        .setScale(2, RoundingMode.HALF_UP)
        .doubleValue();
  }
}