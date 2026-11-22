package ar.edu.utn.frba.ddsi.incentivos.models.entities.regla;

import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.chrono.ChronoLocalDate;

@Entity
@DiscriminatorValue("RACHA")
public class ReglaRacha extends Regla {
  @Column(name = "ultimaFechaDonacion")
  private LocalDate ultimaFechaDonacion;

  @Override
  public Integer procesar(Donacion donacion, Integer progresoActual) {
    if (donacion.isExitosa() || donacion.getFecha() == null) return progresoActual;
    if (ultimaFechaDonacion != null && esMismoMes(ultimaFechaDonacion, donacion.getFecha())) {
      return Math.max(progresoActual, 1);
    }
    boolean mantieneRacha = ultimaFechaDonacion != null && esMesConsecutivo(ultimaFechaDonacion, donacion.getFecha());
    ultimaFechaDonacion = LocalDate.from(donacion.getFecha());
    return mantieneRacha ? progresoActual + 1 : 1;
  }

  private boolean esMismoMes(LocalDate fechaAnterior, LocalDateTime fechaActual) {
    return fechaAnterior.getYear() == fechaActual.getYear()
        && fechaAnterior.getMonth() == fechaActual.getMonth();
  }

  private boolean esMesConsecutivo(LocalDate fechaAnterior, LocalDateTime fechaActual) {
    if (fechaAnterior.isAfter(ChronoLocalDate.from(fechaActual))) return false;
    Period periodo = Period.between(fechaAnterior.withDayOfMonth(1), LocalDate.from(fechaActual.withDayOfMonth(1)));
    return periodo.getMonths() == 1 && periodo.getYears() == 0;
  }
}