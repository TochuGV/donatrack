package ar.edu.utn.frba.ddsi.logistica.schedulers;

import ar.edu.utn.frba.ddsi.logistica.services.RutaService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class GeneracionRutasSchedulers {
  private final RutaService service;

  public GeneracionRutasSchedulers(RutaService service) {
    this.service = service;
  }

  @Scheduled(initialDelay = 15000, fixedRate = 60000)
  //@Scheduled(cron = "0 0 2 * * ?", zone = "America/Argentina/Buenos_Aires")
  public void generarRutasDiarias() {
    this.service.generarRutas();
  }
}
