package ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

@Component
public class Segmentador {
  public List<DonacionSegmentada> segmentarCarga(LoteDeDonacion loteInicial) {
    // a partir de una carga, separamos por subcategoria, y dentro de subcategoria, por clave de estado
    // si es perecible, por fecha, si es utilizable, por uso.
    Map<ClaveAgrupacion, List<ItemBien>> grupos = new HashMap<>();
    //creamos un diccionario, con una clave agrupacion (subcategoria y clave) y una lista de itembienes
    for (ItemBien item : loteInicial.getBienesAsociados()) {
      ClaveAgrupacion clave = item.obtenerClaveAgrupacion();
      grupos.computeIfAbsent(clave, claveA -> new ArrayList<>()).add(item);
    }

    List<DonacionSegmentada> donaciones = grupos.entrySet().stream()
        .map(e ->
            new DonacionSegmentada(
                e.getValue(),
                e.getValue().getFirst().obtenerSubcategoria(),
                loteInicial)
       )
        .collect(toList());

    return donaciones;
  }
}
