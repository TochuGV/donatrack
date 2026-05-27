package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;

import java.time.LocalDate;
import java.time.Period;

public class ReglaRacha implements Regla {
  private LocalDate ultimaFechaDonacion;

  @Override
  public Integer procesar(Donacion donacion, Integer progresoActual) {
    boolean mantieneRacha = ultimaFechaDonacion != null && esMesConsecutivo(ultimaFechaDonacion, donacion.getFecha());
    ultimaFechaDonacion = donacion.getFecha();
    return mantieneRacha ? progresoActual + 1 : 1;
  }

  public boolean esMesConsecutivo(LocalDate fechaAnterior, LocalDate fechaActual) {
    if (fechaAnterior.isAfter(fechaActual)) return false;
    Period periodo = Period.between(fechaAnterior.withDayOfMonth(1), fechaActual.withDayOfMonth(1));
    return periodo.getMonths() == 1 && periodo.getYears() == 0;
  }
}