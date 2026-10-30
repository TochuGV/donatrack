package ar.edu.utn.frba.ddsi.frontend.clients;

import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.auth.AuthResponse;
import ar.edu.utn.frba.ddsi.frontend.clients.autenticacion.dto.auth.RefreshRequest;
import ar.edu.utn.frba.ddsi.common.dto.pageable.PageResponse;
import ar.edu.utn.frba.ddsi.common.dto.pageable.SliceResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;

@Service
public class WebApiCallerService {

  private final WebClient webClient;
  private final String authServiceUrl;

  public WebApiCallerService(@Value("${auth.service.url}") String authServiceUrl) {
    this.webClient = WebClient.builder().build();
    this.authServiceUrl = authServiceUrl;
  }

  /**
   * Ejecuta una llamada al API con manejo automático de refresh token
   * @param apiCall función que ejecuta la llamada al API
   * @return resultado de la llamada al API
   */
  public <T> T executeWithTokenRetry(ApiCall<T> apiCall) {
    String accessToken = getAccessTokenFromSession();
    String refreshToken = getRefreshTokenFromSession();

    if (accessToken == null) throw new IllegalStateException("No hay token de acceso disponible");

    try {
      return apiCall.execute(accessToken);
    } catch (WebClientResponseException e) {
      if ((e.getStatusCode() == HttpStatus.UNAUTHORIZED || e.getStatusCode() == HttpStatus.FORBIDDEN) && refreshToken != null) {
        try {
          AuthResponse newTokens = refreshToken(refreshToken);
          return apiCall.execute(newTokens.accessToken());
        } catch (Exception ex) {
          throw new RuntimeException("Hubo un error al refrescar token y reintentar: " + ex.getMessage(), ex);
        }
      }
      //if (e.getStatusCode() == HttpStatus.NOT_FOUND)
      throw new RuntimeException("Hubo un error en la llamada a la API: " + e.getMessage(), e);
    } catch (Exception e) {
      throw new RuntimeException("Hubo un error de conexión con el servicio: " + e.getMessage(), e);
    }
  }

  /**
   * Ejecuta una llamada HTTP GET
   */
  public <T> T get(String url, Class<T> responseType) {
    return executeWithTokenRetry(accessToken ->
        webClient
            .get()
            .uri(url)
            .header("Authorization", "Bearer " + accessToken)
            .retrieve()
            .bodyToMono(responseType)
            .block()
    );
  }

  /**
   * Ejecuta una llamada HTTP GET pública (sin requerir token de sesión)
   */
  public <T> T getPublic(String url, Class<T> responseType) {
    try {
      return webClient
          .get()
          .uri(url)
          .retrieve()
          .bodyToMono(responseType)
          .block();
    } catch (WebClientResponseException e) {
      throw new RuntimeException("Hubo un error en la llamada a la API: " + e.getMessage(), e);
    } catch (Exception e) {
      throw new RuntimeException("Hubo un error de conexión con el servicio: " + e.getMessage(), e);
    }
  }

  /**
   * Ejecuta una llamada HTTP GET pública que retorna una lista (sin requerir token de sesión)
   */
  public <T> List<T> getListPublic(String url, Class<T> responseType) {
    try {
      return webClient
          .get()
          .uri(url)
          .retrieve()
          .bodyToFlux(responseType)
          .collectList()
          .block();
    } catch (WebClientResponseException e) {
      throw new RuntimeException("Hubo un error en la llamada a la API: " + e.getMessage(), e);
    } catch (Exception e) {
      throw new RuntimeException("Hubo un error de conexión con el servicio: " + e.getMessage(), e);
    }
  }

  /**
   * Ejecuta una llamada HTTP GET pública que retorna un SliceResponse (sin requerir token de sesión)
   */
  public <T> SliceResponse<T> getSlicePublic(
      String url, ParameterizedTypeReference<SliceResponse<T>> typeReference) {
    try {
      return webClient
          .get()
          .uri(url)
          .retrieve()
          .bodyToMono(typeReference)
          .block();
    } catch (WebClientResponseException e) {
      throw new RuntimeException("Hubo un error en la llamada a la API: " + e.getMessage(), e);
    } catch (Exception e) {
      throw new RuntimeException("Hubo un error de conexión con el servicio: " + e.getMessage(), e);
    }
  }

//Esto es para paginas, de forma que se puede explicitar el tipo de DTO
  //que envuelven
  public <T> PageResponse<T> getPage(
      String url, ParameterizedTypeReference<PageResponse<T>> typeReference) {
    return executeWithTokenRetry(accessToken ->
        webClient
            .get()
            .uri(url)
            .header("Authorization", "Bearer " + accessToken)
            .retrieve()
            .bodyToMono(typeReference)
            .block()
    );
  }
  /**
   * Ejecuta una llamada HTTP GET que retorna una lista
   */
  public <T> java.util.List<T> getList(String url, Class<T> responseType) {
    return executeWithTokenRetry(accessToken ->
        webClient
            .get()
            .uri(url)
            .header("Authorization", "Bearer " + accessToken)
            .retrieve()
            .bodyToFlux(responseType)
            .collectList()
            .block()
    );
  }

  /**
   * Ejecuta una llamada HTTP POST
   */
  public <T> T post(String url, Object body, Class<T> responseType) {
    return executeWithTokenRetry(accessToken ->
        webClient
            .post()
            .uri(url)
            .header("Authorization", "Bearer " + accessToken)
            .bodyValue(body)
            .retrieve()
            .bodyToMono(responseType)
            .block()
    );
  }

  /**
   * Ejecuta una llamada HTTP POST sin body
   */
  public <T> T postNoBody(String url, Class<T> responseType) {
    return executeWithTokenRetry(accessToken ->
      webClient
        .post()
        .uri(url)
        .header("Authorization", "Bearer " + accessToken)
        .retrieve()
        .bodyToMono(responseType)
        .block()
    );
  }

  /**
   * Ejecuta una llamada HTTP POST enviando un archivo multipart
   */
  public <T> T postMultipart(String url, MultipartFile archivo, String partName, Class<T> responseType) {
    return executeWithTokenRetry(accessToken -> {
      MultipartBodyBuilder builder = new MultipartBodyBuilder();
      builder.part(partName, archivo.getResource());

      return webClient
          .post()
          .uri(url)
          .header("Authorization", "Bearer " + accessToken)
          .contentType(MediaType.MULTIPART_FORM_DATA)
          .body(BodyInserters.fromMultipartData(builder.build()))
          .retrieve()
          .bodyToMono(responseType)
          .block();
    });
  }

  public <T> T put(String url, Object body, Class<T> responseType) {
    return executeWithTokenRetry(accessToken ->
        webClient
            .put()
            .uri(url)
            .header("Authorization", "Bearer " + accessToken)
            .bodyValue(body)
            .retrieve()
            .bodyToMono(responseType)
            .block()
    );
  }

  /**
   * Ejecuta una llamada HTTP PATCH
   */
  public <T> T patch(String url, Object body, Class<T> responseType) {
    return executeWithTokenRetry(accessToken ->
      webClient
        .patch()
        .uri(url)
        .header("Authorization", "Bearer " + accessToken)
        .bodyValue(body)
        .retrieve()
        .bodyToMono(responseType)
        .block()
    );
  }

  /**
   * Ejecuta una llamada HTTP PATCH sin body
   */
  public <T> T patchNoBody(String url, Class<T> responseType) {
    return executeWithTokenRetry(accessToken ->
      webClient
        .patch()
        .uri(url)
        .header("Authorization", "Bearer " + accessToken)
        .retrieve()
        .bodyToMono(responseType)
        .block()
    );
  }

  /**
   * Ejecuta una llamada HTTP DELETE
   */
  public void delete(String url) {
    executeWithTokenRetry(accessToken -> {
      webClient
          .delete()
          .uri(url)
          .header("Authorization", "Bearer " + accessToken)
          .retrieve()
          .bodyToMono(Void.class)
          .block();
      return null;
    });
  }

  /**
   * Refresca el access token usando el refresh token
   */
  private AuthResponse refreshToken(String refreshToken) {
    RefreshRequest request = RefreshRequest.builder().refreshToken(refreshToken).build();

    AuthResponse response = webClient
      .post()
      .uri(authServiceUrl + "/auth/refresh")
      .bodyValue(request)
      .retrieve()
      .bodyToMono(AuthResponse.class)
      .block();
    if (response != null && response.accessToken() != null) {
      updateTokensInSession(response.accessToken(), response.refreshToken());
    }
    return response;
  }

  /**
   * Obtiene el access token de la sesión
   */
  private String getAccessTokenFromSession() {
    ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    HttpServletRequest request = attributes.getRequest();
    return (String) request.getSession().getAttribute("accessToken");
  }

  /**
   * Obtiene el refresh token de la sesión
   */
  private String getRefreshTokenFromSession() {
    ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    HttpServletRequest request = attributes.getRequest();
    return (String) request.getSession().getAttribute("refreshToken");
  }

  /**
   * Actualiza los tokens en la sesión
   */
  private void updateTokensInSession(String accessToken, String refreshToken) {
    ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
    HttpServletRequest request = attributes.getRequest();

    request.getSession().setAttribute("accessToken", accessToken);
    request.getSession().setAttribute("refreshToken", refreshToken);
  }

  /**
   * Interfaz funcional para ejecutar llamadas al API con token
   */
  @FunctionalInterface
  public interface ApiCall<T> {
    T execute(String accessToken);
  }
}
