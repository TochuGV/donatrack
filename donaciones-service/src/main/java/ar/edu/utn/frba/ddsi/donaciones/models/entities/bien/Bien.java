package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Medida;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.medida.Unidad;
import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class Bien {

  private Subcategoria subcategoria;
  private String descripcion;
  private Foto foto;

  private LocalDate fechaDeVencimiento;
  private EstadoDeUso estadoDeUso;

  private Medida largo;
  private Medida ancho;
  private Medida altura;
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


