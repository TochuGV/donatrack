package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("DONACIONES_EXITOSAS")
public class ReglaDonacionesExitosas extends Regla {
  @Column(name = "cantidadDonacionesExitosas")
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
