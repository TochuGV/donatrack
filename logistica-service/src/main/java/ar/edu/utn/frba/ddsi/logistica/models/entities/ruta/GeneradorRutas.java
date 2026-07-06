package ar.edu.utn.frba.ddsi.logistica.models.entities.ruta;

import ar.edu.utn.frba.ddsi.logistica.dto.entrega.EntregaDTO;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.entrega.Entrega;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@AllArgsConstructor
public class GeneradorRutas {
  private GeneradorRutasAPI generadorRutasAPI;

  public List<Ruta> generarRutas(List<EntregaDTO> entregas, List<Camion> camiones){
    return this.generadorRutasAPI.generarRutas(entregas, camiones);
  }
}
