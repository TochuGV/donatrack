package ar.edu.utn.frba.ddsi.donaciones.schedulers;

import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaJuridicaService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class LogisticaScheduler {
  private final DonacionService service;

  public LogisticaScheduler(DonacionService service) {
    this.service = service;
  }

  @Scheduled(cron = "0 0 2 * * ?", zone = "America/Argentina/Buenos_Aires")
  public void enviarDatosDeLogistica() {
    //TODO
  }

}
