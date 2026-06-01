package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

import java.time.LocalDate;
import org.springframework.cglib.core.Local;

public enum Periodo {
  DIARIO {
    @Override
    public LocalDate sumarPeriodo(LocalDate fecha) {
      return fecha.plusDays(1);
    }
  },
  SEMANAL {
    @Override
    public LocalDate sumarPeriodo(LocalDate fecha) {
      return fecha.plusWeeks(1);
    }
  },
  MENSUAL {
    @Override
    public LocalDate sumarPeriodo(LocalDate fecha) {
      return fecha.plusMonths(1);
    }
  },
  ANUAL {
    @Override
    public LocalDate sumarPeriodo(LocalDate fecha) {
      return fecha.plusYears(1);
    }
  };

  public abstract LocalDate sumarPeriodo(LocalDate fecha);
}
