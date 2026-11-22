package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("HABIL_DONADOR")
public class ReglaHabilDonador extends Regla {
  @Override
  public Integer procesar(Donacion donacion, Integer progresoActual) {
    if (donacion.isExitosa()) return progresoActual;
    if (donacion.getCantidadBienes() != null) return Math.max(progresoActual, donacion.getCantidadBienes());
    return progresoActual;
  }
}
