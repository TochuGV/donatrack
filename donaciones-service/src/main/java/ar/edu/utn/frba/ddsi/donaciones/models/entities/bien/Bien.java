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
  private UnidadDeMedida unidadDeMedida;
  //TODO: Constructor de Bien
  /*public Bien(){
    return null;
  }*/

  public ClaveAgrupacion obtenerClaveAgrupacion() {
    return new ClaveAgrupacion(getSubcategoria().getIdSubcategoria(), obtenerCondicionAgrupacion());
  }

  public String obtenerCondicionAgrupacion(){
    if(fechaDeVencimiento != null) { return fechaDeVencimiento.toString(); }
    if(estadoDeUso != null) { return estadoDeUso.name(); }
    return "";
  }
}


