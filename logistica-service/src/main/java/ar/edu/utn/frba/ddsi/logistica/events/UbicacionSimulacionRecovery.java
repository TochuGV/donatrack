package ar.edu.utn.frba.ddsi.logistica.events;

import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.ubicacion.Ubicacion;
import ar.edu.utn.frba.ddsi.logistica.models.entities.viaje.Viaje;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.ViajeRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class UbicacionSimulacionRecovery {
  private final ViajeRepository viajeRepository;
  private final UbicacionMockPublisher ubicacionMockPublisher;
  private final CalculoUbicacionMock calculoUbicacion;

  @EventListener(ApplicationReadyEvent.class)
  public void reanudarViajesActivos() {
    List<Viaje> viajesActivos;
    try {
      viajesActivos = this.viajeRepository.findAllActivos();
    } catch (Exception e) {
      log.error("No se pudieron consultar viajes activos para reanudar simulaciones de ubicación", e);
      return;
    }

    if (viajesActivos == null || viajesActivos.isEmpty()) {
      log.info("Recuperación de simulaciones de ubicación completada | viajesActivos=0");
      return;
    }

    int reactivados = 0;
    for (Viaje viaje : viajesActivos) {
      try {
        if (this.reanudarViaje(viaje)) {
          reactivados++;
        }
      } catch (Exception e) {
        log.error("Error reanudando simulación de ubicación | viajeId={}",
            viaje != null ? viaje.getId() : null, e);
      }
    }

    log.info("Recuperación de simulaciones de ubicación completada | viajesActivos={} reactivados={}",
        viajesActivos.size(), reactivados);
  }

  private boolean reanudarViaje(Viaje viaje) {
    if (viaje == null || !viaje.isActivo() || viaje.getRuta() == null) {
      return false;
    }

    Camion camion = viaje.obtenerCamion();
    if (camion == null || camion.getPatente() == null) {
      log.warn("Simulación de ubicación no reanudada por camión inválido | viajeId={}", viaje.getId());
      return false;
    }

    Ubicacion ubicacionActual = viaje.getUbicacionActual();
    List<Ubicacion> paradasPendientes = viaje.obtenerParadasPendientes();
    if (ubicacionActual == null || paradasPendientes.isEmpty()) {
      log.info("Simulación de ubicación omitida (sin paradas pendientes) | viajeId={} patente={}",
          viaje.getId(), camion.getPatente());
      return false;
    }

    if (paradasPendientes.size() == 1
        && this.calculoUbicacion.llegoA(ubicacionActual, paradasPendientes.getFirst())) {
      log.info("Simulación de ubicación omitida (camión ya en última parada) | viajeId={} patente={}",
          viaje.getId(), camion.getPatente());
      return false;
    }

    return this.ubicacionMockPublisher.reanudarSiNoEstaActiva(
        camion.getPatente(),
        ubicacionActual,
        paradasPendientes
    );
  }
}
