package ar.edu.utn.frba.ddsi.donaciones.clients;

import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.DireccionDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.NominatimResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.entidadBeneficiaria.UbicacionDTO;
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
      System.err.println("Dirección vacía o nula, no se puede geocodificar.");
      return null;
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

      ResponseEntity<NominatimResponseDTO[]> response = restTemplate.exchange(
          uri, HttpMethod.GET, entity, NominatimResponseDTO[].class
      );

      NominatimResponseDTO[] resultados = response.getBody();

      if (resultados != null && resultados.length > 0) {
        return new UbicacionDTO(
            Double.parseDouble(resultados[0].lat()),
            Double.parseDouble(resultados[0].lon())
        );
      }

      System.out.println("Nominatim no encontró la dirección exacta: " + calle);
    } catch (HttpClientErrorException e) {
      System.err.println("Error HTTP " + e.getStatusCode()
          + " de Nominatim. Body: " + e.getResponseBodyAsString());
    } catch (HttpServerErrorException e) {
      System.err.println("Error de servidor " + e.getStatusCode()
          + " en Nominatim.");
    } catch (Exception e) {
      System.err.println("Error de red con Nominatim para '" + calle + "'. Causa: " + e.getMessage());
    }

    return null;
  }
}