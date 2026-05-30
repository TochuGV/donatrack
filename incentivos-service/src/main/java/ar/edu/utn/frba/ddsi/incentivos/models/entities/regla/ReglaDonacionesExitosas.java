package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;

public class ReglaDonacionesExitosas implements Regla {
  private Integer cantidadDonacionesExitosas = 0;

  @Override
  public Integer procesar(Donacion donacion, Integer progresoActual) {
    if (donacion.isExitosa()) {
      this.cantidadDonacionesExitosas++;
      return progresoActual + 1;
    }
    return progresoActual;
  }
}
