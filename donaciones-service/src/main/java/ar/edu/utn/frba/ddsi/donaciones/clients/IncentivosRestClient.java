package ar.edu.utn.frba.ddsi.donaciones.clients;

import ar.edu.utn.frba.ddsi.donaciones.config.RestIncentivosProperties;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.NovedadDonacionesDTO;
import java.net.URI;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ReferenciaExternaRequestDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class IncentivosRestClient {
  private final RestTemplate restTemplate;
  private final RestIncentivosProperties propiedades;

  public IncentivosRestClient(RestTemplate restTemplate, RestIncentivosProperties propiedades){
    this.restTemplate = restTemplate;
    this.propiedades = propiedades;
  }

  public void enviarDonaciones(NovedadDonacionesDTO request){
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
        .path("/novedades/donaciones")
        .build()
        .toUri();
    restTemplate.postForObject(uri, request, Void.class);
  }
  /* TODO: no se usa más, ya que siempre se envia una lista, aunque sea un solo elemento
  public void enviarDonacion(NovedadDonacionesDTO request){
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
            .path("/novedades/donaciones")
            .build()
            .toUri();
    System.out.println(">>> URL de destino: " + uri.toString());
    restTemplate.postForObject(uri, request, Void.class);
  }*/

  public void enviarDonante(ReferenciaExternaRequestDTO request){
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
            .path("/novedades/donantes")
            .build()
            .toUri();
    restTemplate.postForObject(uri, request, Void.class);
  }
}