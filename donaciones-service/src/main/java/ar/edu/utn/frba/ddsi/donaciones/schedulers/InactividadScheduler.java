package ar.edu.utn.frba.ddsi.donaciones.schedulers;


import ar.edu.utn.frba.ddsi.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaJuridicaService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class InactividadScheduler {
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;

  public InactividadScheduler(PersonaHumanaService humanaService, PersonaJuridicaService juridicaService){
    this.personaHumanaService = humanaService;
    this.personaJuridicaService = juridicaService;
  }

  @Scheduled(cron = "0 0 1 * * ?", zone = "America/Argentina/Buenos_Aires")
  public void notificarDonantesInactivos(){
    this.personaHumanaService.notificarDonantesInactivos();
    this.personaJuridicaService.notificarDonantesInactivos();
  }
}
