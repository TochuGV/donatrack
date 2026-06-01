package ar.edu.utn.frba.ddsi.donaciones.schedulers;

import ar.edu.utn.frba.ddsi.donaciones.services.AsignacionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AsignacionesScheduler {
  private final AsignacionService asignacionService;

  public AsignacionesScheduler(AsignacionService asignacionService){
    this.asignacionService = asignacionService;
  }

  @Scheduled(cron = "0 0 3 * * ?", zone = "America/Argentina/Buenos_Aires")
  public void evaluarAsignacion(){
    this.asignacionService.cargarRankings();
  }

}
