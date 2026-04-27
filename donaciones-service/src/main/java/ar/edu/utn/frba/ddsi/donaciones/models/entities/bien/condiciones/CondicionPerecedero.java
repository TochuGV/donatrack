package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.condiciones;

import lombok.Getter;

import java.time.LocalDate;

public class CondicionPerecedero implements CondicionDeEstado {
  @Getter
  private LocalDate fechaDeVencimiento;

  @Override
  public boolean verificarEstado() {
    return fechaDeVencimiento.isAfter(LocalDate.now());
  }

  @Override
  public String obtenerCondicionAgrupacion(){
    return fechaDeVencimiento.toString();
  }


}
