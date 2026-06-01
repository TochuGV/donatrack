package ar.edu.utn.frba.ddsi.donaciones.controllers;

import ar.edu.utn.frba.ddsi.donaciones.dto.donantes.DonanteContactoResponseDTO;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/donantes")
public class PersonaDonanteController {
  private final PersonaDonanteService donanteService;

  public PersonaDonanteController(PersonaDonanteService donanteService){
    this.donanteService = donanteService;
  }

  @GetMapping("/{tipo}/{id}/contacto")
  public DonanteContactoResponseDTO getContacto(@PathVariable String tipo, @PathVariable Long id) {
    return this.donanteService.findContacto(tipo, id);
  }

}
