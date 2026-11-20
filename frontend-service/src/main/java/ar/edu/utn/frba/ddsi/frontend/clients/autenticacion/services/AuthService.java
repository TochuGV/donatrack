package ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.services;

import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.auth.LoginRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.Map;

@Service
public class AuthService {
  private final WebClient webClient;
  private final String authServiceUrl;

  public AuthService(
    WebClient.Builder webClientBuilder,
    @Value("${autenticacion.service.url}") String authServiceUrl) {
    this.webClient = webClientBuilder.build();
    this.authServiceUrl = authServiceUrl;
  }

  public AuthResponse login(LoginRequest request) {
    try {
      return webClient
        .post()
        .uri(authServiceUrl + "/auth")
        .bodyValue(Map.of(
          "username", request.username(),
          "password", request.password()
        ))
        .retrieve()
        .bodyToMono(AuthResponse.class)
        .block();
    } catch (WebClientResponseException e) {
      if (e.getStatusCode() == HttpStatus.NOT_FOUND || e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
        return null;
      }
      throw new RuntimeException("Hubo un error en el servicio de Autenticación: " + e.getMessage(), e);
    } catch (Exception e) {
      throw new RuntimeException("Hubo un error de conexión con el servicio de Autenticación: " + e.getMessage(), e);
    }
  }
}
