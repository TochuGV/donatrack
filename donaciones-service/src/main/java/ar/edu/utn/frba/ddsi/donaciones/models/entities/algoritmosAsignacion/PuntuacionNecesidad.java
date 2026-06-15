package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

public final class PuntuacionNecesidad {
  private final Necesidad necesidad;
  private final Double puntaje;
  @Setter
  private Integer puesto;

  public PuntuacionNecesidad(
      Necesidad necesidad,
      Double puntaje
  ) {
    this.necesidad = necesidad;
    this.puntaje = puntaje;
  }

  public Necesidad necesidad() {
    return necesidad;
  }

  public Double puntaje() {
    return puntaje;
  }

  public Integer puesto() { return  puesto; }

  @Override
  public boolean equals(Object obj) {
    if (obj == this) return true;
    if (obj == null || obj.getClass() != this.getClass()) return false;
    var that = (PuntuacionNecesidad) obj;
    return Objects.equals(this.necesidad, that.necesidad) &&
        Objects.equals(this.puntaje, that.puntaje);
  }

  @Override
  public int hashCode() {
    return Objects.hash(necesidad, puntaje);
  }

  @Override
  public String toString() {
    return "PuntuacionNecesidad[" +
        "necesidad=" + necesidad + ", " +
        "puntaje=" + puntaje + ']';
  }
}
