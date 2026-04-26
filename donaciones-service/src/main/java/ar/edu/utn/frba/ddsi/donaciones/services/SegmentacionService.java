package ar.edu.utn.frba.ddsi.donaciones.services;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.ItemBienDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.CargaUnica;

import java.util.List;

public interface SegmentacionService {
  public CargaUnica segmentarCarga(Long idDonante, String descripcion,List<ItemBien> itemBienes);
}
