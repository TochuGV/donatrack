package ar.edu.utn.frba.ddsi.donaciones.clients;

import ar.edu.utn.frba.ddsi.donaciones.config.RestIncentivosProperties;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.NotificacionDonacionDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class IncentivosRestClient {
  private final RestTemplate restTemplate;
  private final RestIncentivosProperties propiedades;

  public IncentivosRestClient(RestTemplate restTemplate, RestIncentivosProperties propiedades){
    this.restTemplate = restTemplate;
    this.propiedades = propiedades;
  }
  public void postearUrl(String url, NotificacionDonacionDTO request){
    restTemplate.postForObject(url, request, Void.class);
  }
}
