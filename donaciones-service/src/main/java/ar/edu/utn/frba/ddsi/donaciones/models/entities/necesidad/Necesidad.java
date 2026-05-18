package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;


import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Necesidad {
  private long necesidadId; //temporal, solo para la implementacion de esta primera entrega
  private Subcategoria subCategoria;
  private String descripcion;
  private Periodo periodo;
  private Integer cantidadRecibida;
  private Integer cantidadObjetivo;
  private EntidadBeneficiaria entidadBeneficiaria;

  public Boolean esRecurrente() {
    return this.periodo != null;
  }

  public boolean estaSatisfecha() {
    if (cantidadRecibida == null || cantidadObjetivo == null) {
      throw new IllegalStateException("La necesidad no está correctamente inicializada");
    }
    //TODO: A la hora de querer persistir los datos tendriamos que guardar las fechas en las que se hicieron las entregas y/o fue satisfecha la necesidad
    return cantidadRecibida >= cantidadObjetivo;
  }
  //private TipoNecesidadEstrategia tipo;
  //private List<ItemBien> bienes;

  public void cambiarDescripcion(String descripcion) {
    this.descripcion = descripcion;
  }

  public void cambiarPeriodo(Periodo periodo) {
    this.periodo = periodo;
  }

}
