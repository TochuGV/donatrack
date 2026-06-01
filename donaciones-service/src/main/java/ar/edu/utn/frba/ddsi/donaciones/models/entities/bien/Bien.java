package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.UnidadDeMedida;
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

  public Bien(Subcategoria subcategoria,String descripcion, LocalDate fechaDeVencimiento, EstadoDeUso estadoDeUso, Foto foto) {
    this.descripcion = descripcion;
    this.subcategoria = subcategoria;
    this.fechaDeVencimiento = fechaDeVencimiento;
    this.estadoDeUso = estadoDeUso;
    this.foto = foto;
  }
  //TODO: Constructor de Bien
  /*public Bien(){
    return null;
  }*/

  public ClaveAgrupacion obtenerClaveAgrupacion() {
    return new ClaveAgrupacion(getSubcategoria().getId(), obtenerCondicionAgrupacion());
  }

  public String obtenerCondicionAgrupacion(){
    if(fechaDeVencimiento != null) return fechaDeVencimiento.toString();
    if(estadoDeUso != null) return estadoDeUso.name();
    return "";
  }

  public Boolean estaVencido() {
    return fechaDeVencimiento != null && fechaDeVencimiento.isBefore(LocalDate.now());
  }
}


