package ar.edu.utn.frba.ddsi.incentivos.models.entities.donante;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import lombok.Getter;
import lombok.Setter;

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
    return (double) this.cantidadActual / misionAsociada.getCantidadObjetivo();
  }
}
