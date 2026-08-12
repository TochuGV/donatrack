package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import java.util.List;

public interface GeneradorRutasAPI {
  void generarRutas(List<EntregaDTO> entregas, List<Camion> camiones);
}