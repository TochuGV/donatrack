package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import java.time.LocalDate;

public class CondicionPerecedero implements CondicionDeEstado {
  private LocalDate fechaDeVencimiento;

  @Override
  public boolean verificarEstado() {
    return fechaDeVencimiento.isAfter(LocalDate.now());
  }

  @Override
  public String obtenerClaveDeAgrupacion(){
    return fechaDeVencimiento.toString();
  }
}
