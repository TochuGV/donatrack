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

  //@Scheduled(cron = "0 0 2 * * ?", zone = "America/Argentina/Buenos_Aires")
  @Scheduled(fixedRate = 10000)
  public void generarRutasDiarias() {
    this.service.generarRutas();
  }
}
