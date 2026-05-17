package ar.edu.utn.frba.ddsi.donaciones.mappers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.ItemBienDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
public class DonacionMapper {
  public DonacionResponse toResponse(DonacionSegmentada donacion){
  return  new DonacionResponse(
      donacion.getIdDonacion(),
      donacion.getSubCategoria().getNombre(),
      donacion.obtenerCantidadTotal(),
      donacion.obtenerUnidadDeMedida().toString(),
      donacion.getHistorialEstadosDonacion().getLast().getEstadoDonacion().toString(),
      donacion.getHistorialEstadosDonacion().getFirst().getFechaDeRegistro()
    );
  }
}
