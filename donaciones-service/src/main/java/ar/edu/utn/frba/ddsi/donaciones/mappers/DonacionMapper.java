package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.ItemBienDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import org.springframework.stereotype.Component;

@Component
public class DonacionMapper {
  public ItemBien toItemBien(ItemBienDTO dto, Subcategoria subcategoria) {
    /*return new ItemBien(
        this.toBien(dto, subcategoria),
        dto.cantidad()
    );*/
    //TODO: Completar Mappers
    return null;
  }

  public Bien toBien (ItemBienDTO dto, Subcategoria subcategoria) {
    //TODO: Completar Mappers
    return null;
  }
}
