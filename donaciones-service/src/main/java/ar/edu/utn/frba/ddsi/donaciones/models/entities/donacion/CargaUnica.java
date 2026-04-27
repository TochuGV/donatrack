package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

@Getter
@Setter
public class CargaUnica {
  private String descripcion;
  private List<ItemBien> itemBienes;
  private Long idDonante;

  public CargaUnica(Long idDonante, String descripcion, List<ItemBien> itemBienes) {
    this.descripcion = descripcion;
    this.itemBienes = itemBienes;
    this.idDonante = idDonante;
  }

  public List<Donacion> segmentarCarga(Long idDonante, List<ItemBien> itemBienes) {
    // a partir de una carga, separamos por subcategoria, y dentro de subcategoria, por clave de estado
    // si es perecible, por fecha, si es utilizable, por uso.
    Map<ClaveAgrupacion, List<ItemBien>> grupos = new HashMap<>();
    //creamos un diccionario, con una clave agrupacion (subcategoria y clave) y una lista de itembienes
    for (ItemBien item : itemBienes) {
      ClaveAgrupacion clave = item.conseguirClaveAgrupacion();
      grupos.computeIfAbsent(clave, claveA -> new ArrayList<>()).add(item);
    }

    List<Donacion> donaciones = grupos.entrySet().stream()
            .map(e -> new Donacion(
                    e.getValue(),
                    e.getValue().getFirst().conseguirSubcategoria(),
                    idDonante))
            .collect(toList());

    return donaciones;
  }
}


