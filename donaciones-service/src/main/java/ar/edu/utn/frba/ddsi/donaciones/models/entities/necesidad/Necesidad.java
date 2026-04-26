package ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.SubCategoria;
import java.util.List;

public class Necesidad {
  private SubCategoria subCategoria;
  private String descripcion;
  private TipoNecesidadEstrategia tipo;
  private List<ItemBien> bienes;
}
