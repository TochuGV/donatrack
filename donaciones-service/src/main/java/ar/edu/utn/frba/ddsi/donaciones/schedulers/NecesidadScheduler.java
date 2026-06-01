package ar.edu.utn.frba.ddsi.donaciones.schedulers;

import ar.edu.utn.frba.ddsi.donaciones.services.NecesidadService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class NecesidadScheduler {
  private final NecesidadService necesidadService;

  public NecesidadScheduler(NecesidadService necesidadService) {
    this.necesidadService = necesidadService;
  }

  @Scheduled(cron = "0 0 1 * * ?", zone = "America/Argentina/Buenos_Aires")
  public void evaluarNecesidadesRecurrentes() {
    this.necesidadService.evaluacionDiariaNecesidadesVencidas();
  }
}
