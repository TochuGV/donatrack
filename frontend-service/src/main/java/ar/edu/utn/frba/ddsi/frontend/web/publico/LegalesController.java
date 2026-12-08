package ar.edu.utn.frba.ddsi.frontend.web.publico;

import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LegalesController {

  @GetMapping("/legales")
  public String mostrarLegales() {
    return "legales/legales";
  }

  @GetMapping("/privacidad")
  public ResponseEntity<Void> redirectPrivacidad() {
    return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY)
        .location(URI.create("/legales#privacidad"))
        .build();
  }

  @GetMapping("/terminos")
  public ResponseEntity<Void> redirectTerminos() {
    return ResponseEntity.status(HttpStatus.MOVED_PERMANENTLY)
        .location(URI.create("/legales#terminos"))
        .build();
  }
}
