package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.SubCategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.CargaUnica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaDonante.PersonaDonante;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

public class DonacionServiceImpl implements DonacionService {
  public record ClaveAgrupacion(SubCategoria subCategoria, String clave){}

  @Override
  public void segmentarCarga(CargaUnica cargaUnica) {
    long IdDonante = cargaUnica.getIdDonante();
    // a partir de una carga, separamos por subcategoria, y dentro de subcategoria, por clave de estado
    //si es perecible, por fecha, si es utilizable, por uso.
    Map<ClaveAgrupacion, List<ItemBien>> grupos = new HashMap<>();
    //creamos un diccionario, con una clave agrupacion (subcategoria y clave) y una lista de itembienes
    for (ItemBien item : cargaUnica.getBienes()) {
      ClaveAgrupacion clave = item.conseguirClaveAgrupacion();
      grupos.computeIfAbsent(clave, claveA -> new ArrayList<>()).add(item);
    }

    List<Donacion> donaciones = grupos.entrySet().stream()
        .map(e -> new Donacion(
            e.getValue(),
            /*e.getValue().getFirst().conseguirDescripcion(),*/
            e.getValue().getFirst().conseguirSubcategoria(),
            IdDonante))
        .collect(toList());

    // Lo devolvemos o no? Se pasa solamente al repositorio?
    // TODO
  }

  @Override
  public void actualizarDonacionesDe(long idDonante) {
    // TODO
  }
}
