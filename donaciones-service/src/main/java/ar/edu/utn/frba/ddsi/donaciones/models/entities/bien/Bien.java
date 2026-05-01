package ar.edu.utn.frba.ddsi.donaciones.models.entities.bien;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import lombok.Getter;

import java.time.LocalDate;

@Getter
public class Bien {
  private String descripcion;
  private SubCategoria subcategoria;
  private Foto foto;

  private LocalDate fechaDeVencimiento;
  private EstadoDeUso estadoDeUso;
  
  public ClaveAgrupacion obtenerClaveAgrupacion() {
    return new ClaveAgrupacion(getSubcategoria().getIdSubcategoria(), obtenerCondicionAgrupacion());
  }

  public String obtenerCondicionAgrupacion(){
    if(fechaDeVencimiento != null) { return fechaDeVencimiento.toString(); }
    if(estadoDeUso != null) { return estadoDeUso.name(); }
    return "";
  }
}

