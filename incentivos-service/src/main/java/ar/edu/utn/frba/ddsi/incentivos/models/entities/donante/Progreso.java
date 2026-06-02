package ar.edu.utn.frba.ddsi.incentivos.models.entities.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Getter
@Setter
public class Progreso {
  private Integer cantidadActual;
  private final Mision misionAsociada;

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