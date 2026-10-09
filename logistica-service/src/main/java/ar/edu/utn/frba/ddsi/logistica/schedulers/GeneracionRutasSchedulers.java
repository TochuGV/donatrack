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

  //@Scheduled(cron = "0 0 2 * * ?")
  //@Scheduled(initialDelay = 15000, fixedRate = 60000)
  @Scheduled(cron = "0 0 2 * * ?")
  public void generarRutasDiarias() {
    this.service.generarRutas();
  }

  //@Scheduled(cron = "0 5 2 * * ?")
  //@Scheduled(initialDelay = 60000, fixedRate = 60000)
  //public void ejecutarPollingDeEmergencia() {
   // this.service.realizarPolling();
  //}
}
