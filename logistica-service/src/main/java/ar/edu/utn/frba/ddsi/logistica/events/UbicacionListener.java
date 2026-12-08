package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.events.dto.UbicacionEvent;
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
	if (evento == null || evento.patente() == null || evento.ubicacion() == null) {
	  log.warn("Evento de ubicación inválido ignorado | evento={}", evento);
	  return;
	}
	try {
	  viajeService.actualizarViaje(evento.patente(), viajeMapper.toEntity(evento.ubicacion()));
	} catch (ResourceNotFoundException e) {
	  log.debug("Ubicación ignorada por viaje inactivo | patente={}", evento.patente());
	}
  }
}
