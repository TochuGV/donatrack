package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.dto.necesidad.NecesidadUpdateRequest;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.SubCategoria;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Necesidad {
  private long necesidadId; //temporal, solo para la implementacion de esta primera entrega
  private SubCategoria subCategoria;
  private String descripcion;
  private TipoNecesidadEstrategia tipo;
  private List<ItemBien> bienes;


  public void actualizarDatos(NecesidadUpdateRequest request) {
    if (request.descripcion() != null) {
      this.descripcion = request.descripcion();
    }
    if (request.periodo() != null) {
      this.tipo.updatePeriodo(request.periodo());
    }
    if (request.evento() != null) {
      this.tipo.updateEvento(request.evento());
    }
  }
}
