package ar.edu.utn.frba.ddsi.donaciones.clients;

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

  public UbicacionDTO obtenerCoordenadas(String direccion) {
    if (direccion == null || direccion.isBlank()) {
      System.err.println("Dirección vacía o nula, no se puede geocodificar.");
      return null;
    }

    UbicacionDTO ubicacion = buscar(direccion);
    if (ubicacion != null) {
      return ubicacion;
    }

    String sinNumero = quitarNumeroDePuerta(direccion);
    if (!sinNumero.equalsIgnoreCase(direccion)) {
      System.out.println("Reintentando geocodificación sin número de puerta: " + sinNumero);
      ubicacion = buscar(sinNumero);
    }

    return ubicacion;
  }

  private String quitarNumeroDePuerta(String direccion) {
    String[] partes = direccion.split(",", 2);
    String calleSinNumero = partes[0].replaceAll("\\d+", "").trim();
    if (partes.length > 1) {
      return calleSinNumero + ", " + partes[1].trim();
    }
    return calleSinNumero;
  }

  private UbicacionDTO buscar(String direccion) {
    URI uri = UriComponentsBuilder
        .fromUriString(NOMINATIM_URL)
        .queryParam("q", direccion)
        .queryParam("format", "json") 
        .queryParam("limit", 1)
        .queryParam("addressdetails", 1)
        .queryParam("accept-language", "es")
        .queryParam("countrycodes", "ar")
        .build()
        .toUri();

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

      System.out.println("Nominatim no encontró la dirección exacta: " + direccion);

    } catch (HttpClientErrorException e) {
      System.err.println("Error HTTP " + e.getStatusCode()
          + " de Nominatim para '" + direccion + "'. Body: " + e.getResponseBodyAsString());
    } catch (HttpServerErrorException e) {
      System.err.println("Error de servidor " + e.getStatusCode()
          + " en Nominatim para '" + direccion + "'.");
    } catch (Exception e) {
      System.err.println("Error de red con Nominatim para '" + direccion + "'. Causa: " + e.getMessage());
    }

    return null;
  }
}