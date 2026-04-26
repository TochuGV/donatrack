package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.ItemBienDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.CargaUnica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.services.SegmentacionService;
import ar.edu.utn.frba.ddsi.donaciones.utils.ClaveAgrupacion;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

@Service
public class SegmentacionServiceImpl implements SegmentacionService {

  @Override
  public CargaUnica segmentarCarga(Long idDonante, String descripcion, List<ItemBien> itemBienes) {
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

    return new CargaUnica(idDonante, descripcion, donaciones);
  }
}
