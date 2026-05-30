package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.callback.CallbackRequestDTO;
import ar.edu.utn.frba.ddsi.incentivos.services.CallbackService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/callbacks")
public class CallbackController {
  private final CallbackService service;

  public CallbackController(CallbackService service) {
    this.service = service;
  }

  @PostMapping
  public void recibirCallback(@Valid @RequestBody CallbackRequestDTO callback) {
    this.service.loguearCallback(callback);
  }
}
