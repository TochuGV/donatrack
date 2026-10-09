package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.events.dto.UbicacionEvent;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.ViajeMapper;
import ar.edu.utn.frba.ddsi.logistica.services.ViajeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UbicacionListener {
  private final ViajeService viajeService;
  private final ViajeMapper viajeMapper;

  @RabbitListener(queues = "${donatrack.events.queues.ubicacion}")
  public void onUbicacionActualizada(UbicacionEvent evento) {
	try {
	  viajeService.actualizarViaje(evento.patente(), viajeMapper.toEntity(evento.ubicacion()));
	} catch (ResourceNotFoundException e) {
	  log.debug("Se ignora una ubicación para un viaje que ya no está activo: {}", evento.patente());
	}
  }
}
