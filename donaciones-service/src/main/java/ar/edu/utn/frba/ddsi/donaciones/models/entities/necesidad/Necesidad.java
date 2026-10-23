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

  @Column(name = "cantidadObjetivo", columnDefinition = "INTEGER", nullable = false)
  private Integer cantidadObjetivo;

  @Column(name = "progresoObjetivo", columnDefinition = "INTEGER", nullable = false)
  private Integer progresoObjetivo = 0;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "entidadBeneficiariaId", nullable = false)
  private EntidadBeneficiaria entidadBeneficiaria;

  @Setter
  @Column(name = "fechaInicio", columnDefinition = "DATE", nullable = false)
  private LocalDate fechaInicio;

  @Setter
  @Column(name = "fechaFinal", columnDefinition = "DATE")
  private LocalDate fechaFinal;

  @Setter
  @Column(name = "fechaVencimiento", columnDefinition = "DATE")
  private LocalDate fechaVencimiento;
  //este atributo es exclusivo para necesidades recurrentes, ya que si solo se usa un atributo fecha final, no hay auditoria
  //sobre que fecha se completo una necesidad recurrente si esta fue satisfecha antes que su vencimiento, ademas este campo es requerido para la
  //generacion automatica de nuevas necesidades recurrentes
  public Necesidad(Subcategoria subcategoria, String descripcion, Periodo periodo, Integer cantidadObjetivo, EntidadBeneficiaria entidadBeneficiaria) {
    this.subcategoria = subcategoria;
    this.descripcion = descripcion;
    this.periodo = periodo;
    this.cantidadObjetivo = cantidadObjetivo;
    this.progresoObjetivo = 0;
    this.entidadBeneficiaria = entidadBeneficiaria;
    this.fechaInicio = LocalDate.now();
    this.fechaFinal = null;
    this.fechaVencimiento = periodo == null ? null : this.calcularFechaFinal();
  }

  public LocalDate calcularFechaFinal() {
    return this.periodo.sumarPeriodo(this.getFechaInicio());
  }
    
  public void registrarProgreso(Integer nuevoProgreso){
    this.progresoObjetivo += nuevoProgreso;
    if(this.estaSatisfecha()){
      this.fechaFinal = LocalDate.now();
    }
  }

  public Boolean estaActiva() {
    //return !this.estaSatisfecha() && !this.estaVencida();
    return this.fechaFinal == null; //Si tiene fecha de finalizacion es porque se cumplio o se vencio
  }

  public Boolean esRecurrente() {
    return this.periodo != null;
  }

  public Boolean estaSatisfecha() {
    if (progresoObjetivo == null || cantidadObjetivo == null)
      throw new IllegalStateException("La necesidad no está correctamente inicializada");

    return this.progresoObjetivo >= this.cantidadObjetivo;
  }


  public void cambiarDescripcion(String descripcion) {
    this.descripcion = descripcion;
  }

  public void cambiarPeriodo(Periodo periodo) {
    this.periodo = periodo;
    //this.setFechaFinal(calcularFechaFinal());
  }

  public void cambiarCantidadObjetivo(Integer cantidadObjetivo) {
    this.cantidadObjetivo = cantidadObjetivo;
  }

  public Boolean estaVencida() {
    if(this.periodo == null)
      return false;
    return LocalDate.now().isAfter(this.fechaVencimiento);
  }
}
