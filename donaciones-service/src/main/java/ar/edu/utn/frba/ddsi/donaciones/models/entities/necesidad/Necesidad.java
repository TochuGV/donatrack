package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Necesidad {
  @Setter
  private Long necesidadId;
  private Subcategoria subCategoria;
  private String descripcion;
  private Periodo periodo;
  private Integer cantidadObjetivo;
  private EntidadBeneficiaria entidadBeneficiaria;

  public Boolean esRecurrente() {
    return this.periodo != null;
  }

  public Boolean estaSatisfecha(Integer cantidadRecibida) {
    if (cantidadRecibida == null || cantidadObjetivo == null) {
      throw new IllegalStateException("La necesidad no está correctamente inicializada");
    }
    return cantidadRecibida >= cantidadObjetivo;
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

}
