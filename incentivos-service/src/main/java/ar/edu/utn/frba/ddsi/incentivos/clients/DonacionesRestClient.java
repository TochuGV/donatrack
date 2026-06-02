package ar.edu.utn.frba.ddsi.incentivos.clients;

import ar.edu.utn.frba.ddsi.incentivos.config.RestDonacionesProperties;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.DonanteMedioContactoDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.ReferenciaExternaDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Component
public class DonacionesRestClient {
  private final RestTemplate restTemplate;
  private final RestDonacionesProperties propiedades;

  public DonacionesRestClient(RestTemplate restTemplate, RestDonacionesProperties propiedades) {
    this.restTemplate = restTemplate;
    this.propiedades = propiedades;
  }

  public DonacionDTO buscarPorUrl(String url) {
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
            .path(url)
            .build()
            .toUri();
    return restTemplate.getForObject(uri, DonacionDTO.class);
  }

  public DonanteMedioContactoDTO buscarMedioDeContacto(ReferenciaExternaDTO referenciaExternaDTO){
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
            .path("/donantes/" + referenciaExternaDTO.tipoDonante() + "/" + referenciaExternaDTO.id() + "/contacto")
            .build()
            .toUri();
    return restTemplate.getForObject(uri, DonanteMedioContactoDTO.class);
  }

}