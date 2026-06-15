package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;

import java.util.List;
import java.util.Objects;

public final class Ranking {
  private final String origen;
  private final List<PuntuacionNecesidad> candidatos;

  public Ranking(
      String origen,
      List<PuntuacionNecesidad> candidatos
  ) {
    this.origen = origen;
    this.candidatos = candidatos;
  }

  public String origen() {
    return origen;
  }

  public List<PuntuacionNecesidad> candidatos() {
    return candidatos;
  }

  @Override
  public boolean equals(Object obj) {
    if (obj == this) return true;
    if (obj == null || obj.getClass() != this.getClass()) return false;
    var that = (Ranking) obj;
    return Objects.equals(this.origen, that.origen) &&
        Objects.equals(this.candidatos, that.candidatos);
  }

  @Override
  public int hashCode() {
    return Objects.hash(origen, candidatos);
  }

  @Override
  public String toString() {
    return "Ranking[" +
        "origen=" + origen + ", " +
        "candidatos=" + candidatos + ']';
  }
}
