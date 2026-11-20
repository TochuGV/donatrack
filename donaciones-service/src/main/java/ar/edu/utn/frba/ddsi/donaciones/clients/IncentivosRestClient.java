package ar.edu.utn.frba.ddsi.donaciones.clients;

import ar.edu.utn.frba.ddsi.common.utils.SystemJwtGenerator;
import ar.edu.utn.frba.ddsi.donaciones.config.RestIncentivosProperties;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.NovedadDonacionesDTO;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BadGatewayException;
import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.ReferenciaExternaRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@Slf4j
@Component
public class IncentivosRestClient {
  private final RestTemplate restTemplate;
  private final RestIncentivosProperties propiedades;
  @Value("${jwt.secret}")
  private String secret;
  public IncentivosRestClient(@Qualifier("loadBalancedRestTemplate") RestTemplate restTemplate, RestIncentivosProperties propiedades){
    this.restTemplate = restTemplate;
    this.propiedades = propiedades;
  }

  public void enviarDonaciones(NovedadDonacionesDTO request){
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
        .path("/novedades/donaciones")
        .build()
        .toUri();

    String token = SystemJwtGenerator.generarToken(
        "sistema-donaciones",
        List.of("SERV_ENVIAR_DONACIONES"),
        secret
    );
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);

    try {
      HttpEntity<NovedadDonacionesDTO> requestEntity = new HttpEntity<>(request, headers);
      restTemplate.postForObject(uri, requestEntity, Void.class);
      log.info("Novedad de donaciones enviada a incentivos | cantidad={}", request.ids() != null ? request.ids().size() : 0);
    } catch(Exception e) {
      log.error("Error notificando progreso de donaciones a incentivos | cantidad={} mensaje={}",
          request.ids() != null ? request.ids().size() : 0, e.getMessage(), e);
      throw new BadGatewayException("Error al intentar notificar al servicio de incentivos sobre un nuevo progreso de donacion : " + e.getMessage());
    }
  }

  public void enviarDonante(ReferenciaExternaRequest request){
    URI uri = UriComponentsBuilder.fromUriString(propiedades.getBaseUrl())
            .path("/novedades/donantes")
            .build()
            .toUri();
    String token = SystemJwtGenerator.generarToken(
        "sistema-donaciones",
        List.of("SERV_ENVIAR_DONANTE"),
        secret
    );
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(token);

    try {
      HttpEntity<ReferenciaExternaRequest> requestEntity = new HttpEntity<>(request, headers);
      restTemplate.postForObject(uri, requestEntity, Void.class);
      log.info("Nuevo donante sincronizado con incentivos | donanteId={} tipoDonante={}", request.id(), request.tipoDonante());
    } catch(Exception e) {
      log.error("Error registrando donante en incentivos | donanteId={} tipoDonante={} mensaje={}",
          request.id(), request.tipoDonante(), e.getMessage(), e);
      throw new BadGatewayException("Error al intentar registrar un donante al servicio de incentivos : " + e.getMessage());
    }
  }
}