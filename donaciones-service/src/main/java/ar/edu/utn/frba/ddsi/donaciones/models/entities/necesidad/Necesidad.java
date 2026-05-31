package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;


import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Necesidad {
  @Setter
  private Long id;
  private Subcategoria subCategoria;
  private String descripcion;
  private Periodo periodo;
  //se pone en false una vez que se cumple la necesidad
  private Boolean estaActiva = true;
  private Integer cantidadObjetivo;
  private EntidadBeneficiaria entidadBeneficiaria;
  @Setter
  private LocalDate fechaInicio; // agrego para calcular periodo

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

  // plus"Periodo" te devuelve la fecha después de n "Periodos", hoy.plusWeeks(1) de hoy a una semana hacia delante por ejemplo
  public boolean estaVencida(LocalDate hoy) {
    LocalDate fechaLimiteCiclo = switch (this.periodo) {
      case DIARIO -> this.fechaInicio.plusDays(1);
      case SEMANAL -> this.fechaInicio.plusWeeks(1);
      case MENSUAL -> this.fechaInicio.plusMonths(1);
      case ANUAL -> this.fechaInicio.plusYears(1);
    };
    return hoy.isAfter(fechaLimiteCiclo);
  }


  // TODO: podemos agregar un scheduler que use estos metodos (ejecuta a la madrugada).
  public void reiniciarPeriodoPorVencimiento(LocalDate hoy) {
    if (this.esRecurrente()) {
      this.fechaInicio = hoy;
    } else {
      throw new BusinessException("No es posible cambiar el periodo a una necesidad Extraordinaria");
    }
  }

  //Esto se ejecutaria si se cumplio la necesidad, pero ya arranca el nuevo ciclo del periodo
  public void restaurarParaSiguienteCiclo(LocalDate hoy) {
    if (this.esRecurrente() && !this.estaActiva) {
      this.estaActiva = true;
      this.fechaInicio = hoy;
    }
  }

  public void marcarComoIncumplida() {
    this.estaActiva = false;
    //TODO: Acá podriamos cambiar a un estado interno (se tendria que agregar) un Enum
    // de estado de necesidad algo como: NecesidadEstado.VENCIDA_SIN_CUMPLIR (sugerencia)
  }

}
