package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;

import java.time.LocalDate;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access  = AccessLevel.PROTECTED)
@Getter
@Entity
@Table(name = "Bien")
public class Bien {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name="subcategoriaId")
  private Subcategoria subcategoria;

  @Column(name = "descripcion", columnDefinition = "TEXT", nullable = false)
  private String descripcion;

  @Embedded
  private Foto foto;

  @Column(name = "fechaVencimiento", columnDefinition = "DATE")
  private LocalDate fechaDeVencimiento;

  @Enumerated(EnumType.STRING)
  @Column(name = "estadoUso", columnDefinition = "VARCHAR(5)")
  private EstadoDeUso estadoDeUso;

  // ACA EMBEBES LA CLASE MEDIDA
  // Y CON OVERRIDE PODES CAMBIARLE EL NOMBRE AL ATRIBUTO DE LA CLASE ORIGINAL CON EL NOMBRE QUE QUIERAS

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "valor", column = @Column(name = "largoValor", columnDefinition = "FLOAT")),
      @AttributeOverride(name = "unidad", column = @Column(name = "largoUnidad", columnDefinition = "VARCHAR(25)"))
  })
  private Medida largo;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "valor", column = @Column(name = "anchoValor", columnDefinition = "FLOAT")),
      @AttributeOverride(name = "unidad", column = @Column(name = "anchoUnidad", columnDefinition = "VARCHAR(25)"))
  })
  private Medida ancho;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "valor", column = @Column(name = "alturaValor", columnDefinition = "FLOAT")),
      @AttributeOverride(name = "unidad", column = @Column(name = "alturaUnidad", columnDefinition = "VARCHAR(25)"))
  })
  private Medida altura;

  @Embedded
  @AttributeOverrides({
      @AttributeOverride(name = "valor", column = @Column(name = "pesoValor", columnDefinition = "FLOAT")),
      @AttributeOverride(name = "unidad", column = @Column(name = "pesoUnidad", columnDefinition = "VARCHAR(25)"))
  })
  private Medida peso;

  public Bien(Subcategoria subcategoria, String descripcion, LocalDate fechaDeVencimiento, EstadoDeUso estadoDeUso, Foto foto, Medida largo, Medida ancho, Medida altura, Medida peso) {
    this.descripcion = descripcion;
    this.subcategoria = subcategoria;
    this.fechaDeVencimiento = fechaDeVencimiento;
    this.estadoDeUso = estadoDeUso;
    this.foto = foto;

    this.largo = largo;
    this.ancho = ancho;
    this.altura = altura;
    this.peso = peso;
  }


  public Medida obtenerVolumen() {
    double l = largo != null && largo.getValor() != null ? largo.getValor() : 0.0;
    double a = ancho != null && ancho.getValor() != null ? ancho.getValor() : 0.0;
    double h = altura != null && altura.getValor() != null ? altura.getValor() : 0.0;
    return new Medida(l * a * h, Unidad.CENTIMETRO_CUB);
  }


  public ClaveAgrupacion obtenerClaveAgrupacion() {
    return new ClaveAgrupacion(getSubcategoria().getId(), obtenerCondicionAgrupacion());
  }

  public String obtenerCondicionAgrupacion() {
    if (fechaDeVencimiento != null) return fechaDeVencimiento.toString();
    if (estadoDeUso != null) return estadoDeUso.name();
    return "";
  }

  public Boolean estaVencido() {
    return fechaDeVencimiento != null && fechaDeVencimiento.isBefore(LocalDate.now());
  }
}


