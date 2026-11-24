package ar.edu.utn.frba.ddsi.frontend.web.internal.controllers;

import ar.edu.utn.frba.ddsi.frontend.storage.AlmacenamientoService;
import ar.edu.utn.frba.ddsi.frontend.storage.CategoriaArchivo;
import ar.edu.utn.frba.ddsi.frontend.utils.ImagenesUrl;
import ar.edu.utn.frba.ddsi.frontend.utils.JwtClaimsReaderUtil;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/imagenes")
public class ImagenInsigniaInternalController {

  private final AlmacenamientoService almacenamientoService;
  private final JwtClaimsReaderUtil jwtClaimsReaderUtil;

  @PostMapping(value = "/insignias", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
  public ResponseEntity<Map<String, Object>> subirImagenInsignia(
      @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader,
      @RequestParam(value = "imagen", required = false) MultipartFile imagen) {
    if (!esTokenM2mValido(authHeader)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("mensaje", "Token M2M inválido o ausente."));
    }

    if (imagen == null || imagen.isEmpty()) {
      return ResponseEntity.badRequest()
          .body(Map.of("mensaje", "Se requiere una imagen JPG, PNG o WebP válida."));
    }

    try {
      String key = almacenamientoService.guardarImagen(imagen, CategoriaArchivo.INSIGNIAS);
      String url = ImagenesUrl.normalizar(key);

      Map<String, Object> body = new LinkedHashMap<>();
      body.put("key", key);
      if (url != null) {
        body.put("url", url);
      }

      log.info("Imagen de insignia almacenada vía endpoint interno | key={}", key);
      return ResponseEntity.status(HttpStatus.CREATED).body(body);
    } catch (IllegalArgumentException ex) {
      log.warn("Imagen de insignia rechazada por validación | mensaje={}", ex.getMessage());
      return ResponseEntity.badRequest().body(Map.of("mensaje", ex.getMessage()));
    } catch (Exception ex) {
      log.error("Error al almacenar imagen de insignia | mensaje={}", ex.getMessage(), ex);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("mensaje", "No se pudo almacenar la imagen de la insignia."));
    }
  }

  private boolean esTokenM2mValido(String authHeader) {
    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      return false;
    }
    try {
      Claims claims = jwtClaimsReaderUtil.readClaims(authHeader.substring(7));
      String subject = claims.getSubject();
      return "m2m".equals(claims.get("type", String.class))
          && subject != null
          && subject.startsWith("sistema-");
    } catch (JwtException | IllegalArgumentException ex) {
      return false;
    }
  }
}
