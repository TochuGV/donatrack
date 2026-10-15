package ar.edu.utn.frba.ddsi.donaciones.clients;

import ar.edu.utn.frba.ddsi.donaciones.config.RestIncentivosProperties;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.NovedadDonacionesDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BadGatewayException;
import java.net.URI;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ReferenciaExternaRequest;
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
    try {
      restTemplate.postForObject(uri, request, Void.class);
    }catch(Exception e){
      throw new BadGatewayException("Error al intentar notificar al servicio de incentivos sobre un nuevo progreso de donacion : " + e.getMessage());
    }

  }

  public void enviarDonante(ReferenciaExternaRequest request){
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
            .path("/novedades/donantes")
            .build()
            .toUri();
    try {
      restTemplate.postForObject(uri, request, Void.class);
    }catch(Exception e){
      throw new BadGatewayException("Error al intentar registrar un donante al servicio de incentivos : " + e.getMessage());
    }

  }
}