package ar.edu.utn.frba.ddsi.logistica.mappers;

import ar.edu.utn.frba.ddsi.logistica.dto.viaje.ViajeResponse;
import ar.edu.utn.frba.ddsi.logistica.models.entities.dashboard.Viaje;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ViajeMapper {
  private final RutaMapper rutaMapper;

  public ViajeResponse toResponse(Viaje viaje) {
    return new ViajeResponse(
        viaje.getId().toHexString(),
        this.rutaMapper.toResponse(viaje.getRuta()),
        this.rutaMapper.toDto(viaje.getUbicacionActual()),
        viaje.getFechaUltimaActualizacion(),
        viaje.getUbicacionesParadas().stream().map(this.rutaMapper::toDto).toList(),
        viaje.isActivo()
    );
  }
}
