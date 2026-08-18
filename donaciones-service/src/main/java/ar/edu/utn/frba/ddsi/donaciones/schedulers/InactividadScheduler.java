package ar.edu.utn.frba.ddsi.donaciones.schedulers;

import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class InactividadScheduler {
  private final PersonaDonanteService personaDonanteService;

  public InactividadScheduler(PersonaDonanteService personaDonanteService){
    this.personaDonanteService = personaDonanteService;
  }

  //@Scheduled(fixedRate = 30000) (A modo de prueba)
  @Scheduled(cron = "0 0 1 * * ?", zone = "America/Argentina/Buenos_Aires")
  public void notificarDonantesInactivos(){
    this.personaDonanteService.notificarDonantesInactivos();
  }
}
