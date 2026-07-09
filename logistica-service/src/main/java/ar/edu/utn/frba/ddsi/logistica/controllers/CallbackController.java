package ar.edu.utn.frba.ddsi.logistica.controllers;

import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RegistroGrupoResponse;
import ar.edu.utn.frba.ddsi.logistica.services.CallbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/callbacks")
@RequiredArgsConstructor
public class CallbackController {
  private final CallbackService service;

  @GetMapping
  public RegistroGrupoResponse registrarNombreGrupo(){
    return this.service.registrarNombreGrupo();
  }

  @PatchMapping
  public void actualizarWebhook(){
    this.service.actualizarWebhookAlArrancar();
  }
}
