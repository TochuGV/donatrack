package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;

public class ReglaHabilDonador implements Regla {
  @Override
  public Integer procesar(Donacion donacion, Integer progresoActual) {
    if (donacion.getCantidadBienes() != null) return Math.max(progresoActual, donacion.getCantidadBienes());
    return progresoActual;
  }
}
