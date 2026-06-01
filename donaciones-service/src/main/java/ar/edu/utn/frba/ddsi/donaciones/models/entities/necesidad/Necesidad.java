package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
public class Necesidad {
  @Setter
  private Long id;
  private final Subcategoria subcategoria;
  private String descripcion;
  private Periodo periodo;
  private Boolean estaActiva = true; // Se pone en false una vez que se cumple la necesidad.
  private Integer cantidadObjetivo;
  private final EntidadBeneficiaria entidadBeneficiaria;
  private final LocalDate fechaInicio;

  public Necesidad(Subcategoria subcategoria, String descripcion, Periodo periodo, Integer cantidadObjetivo, EntidadBeneficiaria entidadBeneficiaria) {
    this.subcategoria = subcategoria;
    this.descripcion = descripcion;
    this.periodo = periodo;
    this.cantidadObjetivo = cantidadObjetivo;
    this.entidadBeneficiaria = entidadBeneficiaria;
    this.fechaInicio = LocalDate.now();
  }

  public Boolean esRecurrente() {
    return this.periodo != null;
  }

  public Boolean estaSatisfecha(Integer cantidadRecibida) {
    if (cantidadRecibida == null || cantidadObjetivo == null) {
      throw new IllegalStateException("La necesidad no está correctamente inicializada");
    }

    if (cantidadRecibida < this.cantidadObjetivo) {
      return false;
    }

    if (!this.esRecurrente()) {
      return true;
    }

    return !this.estaVencida(LocalDate.now());
  }

  public void completada() {
    this.estaActiva = false;
  }

  public void cambiarDescripcion(String descripcion) {
    this.descripcion = descripcion;
  }

  public void cambiarPeriodo(Periodo periodo) {
    this.periodo = periodo;
  }

  public void cambiarCantidadObjetivo(Integer cantidadObjetivo) {
    this.cantidadObjetivo = cantidadObjetivo;
  }

  public boolean estaVencida(LocalDate hoy) {
    LocalDate fechaLimiteCiclo = switch (this.periodo) {
      case DIARIO -> this.fechaInicio.plusDays(1);
      case SEMANAL -> this.fechaInicio.plusWeeks(1);
      case MENSUAL -> this.fechaInicio.plusMonths(1);
      case ANUAL -> this.fechaInicio.plusYears(1);
    };
    return hoy.isAfter(fechaLimiteCiclo);
  }
}
