package ar.edu.utn.frba.ddsi.donaciones.clients;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.NominatimResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import java.net.URI;

@Slf4j
@Component
public class GeoCodingClient {

  private static final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/search";
  private static final String USER_AGENT = "DonaTrack-TP-UTN/1.0 (contacto@donatrack.com)";

  private final RestTemplate restTemplate;

  public GeoCodingClient(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }

  public UbicacionDTO obtenerCoordenadas(DireccionDTO direccion) {
    if (direccion == null || direccion.calle() == null || direccion.calle().isBlank()) {
      throw new IllegalArgumentException("Dirección vacía o nula, no se puede geocodificar.");
    }

    String calle = direccion.altura() != null ? direccion.calle() + " " + direccion.altura() : direccion.calle();

    UbicacionDTO ubicacion = buscar(calle, direccion.ciudad(), direccion.provincia(), direccion.pais());
    if (ubicacion != null) {
      return ubicacion;
    }

    return ubicacion;
  }

  private UbicacionDTO buscar(String calle, String ciudad, String provincia, String pais) {
    UriComponentsBuilder uriBuilder = UriComponentsBuilder
        .fromUriString(NOMINATIM_URL)
        .queryParam("format", "json")
        .queryParam("limit", 1)
        .queryParam("addressdetails", 1)
        .queryParam("accept-language", "es")
        .queryParam("countrycodes", "ar");

    if (calle != null && !calle.isBlank()) uriBuilder.queryParam("street", calle);
    if (ciudad != null && !ciudad.isBlank()) uriBuilder.queryParam("city", ciudad);
    if (provincia != null && !provincia.isBlank()) uriBuilder.queryParam("state", provincia);
    if (pais != null && !pais.isBlank()) uriBuilder.queryParam("country", pais);

    URI uri = uriBuilder.build().toUri();

    try {
      HttpHeaders headers = new HttpHeaders();
      headers.set("User-Agent", USER_AGENT);
      HttpEntity<Void> entity = new HttpEntity<>(headers);

      ResponseEntity<NominatimResponse[]> response = restTemplate.exchange(
          uri, HttpMethod.GET, entity, NominatimResponse[].class
      );

      NominatimResponse[] resultados = response.getBody();

      if (resultados != null && resultados.length > 0) {
        return new UbicacionDTO(
            Double.parseDouble(resultados[0].lat()),
            Double.parseDouble(resultados[0].lon())
        );
      }

    } catch (HttpClientErrorException e) {
      log.warn("Error de cliente consultando Nominatim | status={} ciudad={} provincia={}",
          e.getStatusCode().value(), ciudad, provincia);
      throw new HttpClientErrorException(e.getStatusCode(), e.getResponseBodyAsString());
    } catch (HttpServerErrorException e) {
      log.error("Error de servidor consultando Nominatim | status={} ciudad={} provincia={}",
          e.getStatusCode().value(), ciudad, provincia, e);
      throw new HttpServerErrorException(e.getStatusCode(), e.getResponseBodyAsString());
    } catch (Exception e) {
      log.error("Error inesperado consultando Nominatim | ciudad={} provincia={}", ciudad, provincia, e);
      throw e;
    }

    log.warn("Sin resultados de geocodificación en Nominatim | ciudad={} provincia={}", ciudad, provincia);
    return null;
  }
}