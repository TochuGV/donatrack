package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.chrono.ChronoLocalDate;

public class ReglaRacha implements Regla {
  private LocalDate ultimaFechaDonacion;

  @Override
  public Integer procesar(Donacion donacion, Integer progresoActual) {
    boolean mantieneRacha = ultimaFechaDonacion != null && esMesConsecutivo(ultimaFechaDonacion, donacion.getFecha());
    ultimaFechaDonacion = LocalDate.from(donacion.getFecha());
    return mantieneRacha ? progresoActual + 1 : 1;
  }

  public boolean esMesConsecutivo(LocalDate fechaAnterior, LocalDateTime fechaActual) {
    if (fechaAnterior.isAfter(ChronoLocalDate.from(fechaActual))) return false;
    Period periodo = Period.between(fechaAnterior.withDayOfMonth(1), LocalDate.from(fechaActual.withDayOfMonth(1)));
    return periodo.getMonths() == 1 && periodo.getYears() == 0;
  }
}