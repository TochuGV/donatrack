package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@NoArgsConstructor(access  = AccessLevel.PROTECTED)
@Getter
@Setter
@Entity
@Table(name = "Necesidad")
public class Necesidad {
  @Setter
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "subcategoriaId", nullable = false)
  private Subcategoria subcategoria;

  @Column(name = "descripcion", columnDefinition = "TEXT", nullable = false)
  private String descripcion;

  @JoinColumn(name = "periodo", columnDefinition = "VARCHAR(8)")
  private Periodo periodo;

  @Column(name = "cantidadObjetivo", columnDefinition = "INTEGER")
  private Integer cantidadObjetivo;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "entidadBeneficiariaId", nullable = false)
  private EntidadBeneficiaria entidadBeneficiaria;

  @Setter
  @Column(name = "fechaInicio", columnDefinition = "DATE", nullable = false)
  private LocalDate fechaInicio;

  @Setter
  @Column(name = "fechaFinal", columnDefinition = "DATE")
  private LocalDate fechaFinal;

  public Necesidad(Subcategoria subcategoria, String descripcion, Periodo periodo, Integer cantidadObjetivo, EntidadBeneficiaria entidadBeneficiaria) {
    this.subcategoria = subcategoria;
    this.descripcion = descripcion;
    this.periodo = periodo;
    this.cantidadObjetivo = cantidadObjetivo;
    this.entidadBeneficiaria = entidadBeneficiaria;
    this.fechaInicio = LocalDate.now();
    this.fechaFinal = periodo == null ? null : this.calcularFechaFinal();
  }

  public LocalDate calcularFechaFinal() {
    return this.periodo.sumarPeriodo(this.getFechaInicio());
  }
    

  public Boolean estaActiva(Integer cantidadRecibida) {
    return !this.estaSatisfecha(cantidadRecibida) && !this.estaVencida();
  }

  public Boolean esRecurrente() {
    return this.periodo != null;
  }

  public Boolean estaSatisfecha(Integer cantidadRecibida) {
    if (cantidadRecibida == null || cantidadObjetivo == null)
      throw new IllegalStateException("La necesidad no está correctamente inicializada");

    return cantidadRecibida >= this.cantidadObjetivo;
  }


  public void cambiarDescripcion(String descripcion) {
    this.descripcion = descripcion;
  }

  public void cambiarPeriodo(Periodo periodo) {
    this.periodo = periodo;
    this.setFechaFinal(calcularFechaFinal());
  }

  public void cambiarCantidadObjetivo(Integer cantidadObjetivo) {
    this.cantidadObjetivo = cantidadObjetivo;
  }

  public Boolean estaVencida() {
    LocalDate fechaFinalizacion = this.calcularFechaFinal();
    if (fechaFinalizacion == null)
      return false;
    return LocalDate.now().isAfter(fechaFinalizacion);
  }
}
