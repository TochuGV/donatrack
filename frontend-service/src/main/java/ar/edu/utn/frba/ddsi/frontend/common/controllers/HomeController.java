package ar.edu.utn.frba.ddsi.frontend.common.controllers;

import ar.edu.utn.frba.ddsi.common.dto.error.PageResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.dto.donacion.FiltrosDonacionDTO;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.EntidadBeneficiariaService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.NecesidadService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.PersonaHumanaService;
import ar.edu.utn.frba.ddsi.frontend.backend.donaciones.services.PersonaJuridicaService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.reactive.function.client.WebClientException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
@RequiredArgsConstructor
public class HomeController {
  private static final Logger LOGGER = LoggerFactory.getLogger(HomeController.class);

  private final NecesidadService necesidadService;
  private final DonacionService donacionService;
  private final PersonaHumanaService personaHumanaService;
  private final PersonaJuridicaService personaJuridicaService;
  private final EntidadBeneficiariaService entidadBeneficiariaService;

  @GetMapping({"/", "/landing", "/views/landing.html"})
  public String home(Model model) {
    LocalDate hoy = LocalDate.now();
    //TODO: SI VAMOS A PAGINAR TODO ESTO, ESTAS LLAMADAS HAY QUE CAMBIARLAS
    /*
    var necesidades =  necesidadService.findAll(0,9);
    var donacionesUltimoAnio = donacionService.findAllFiltered(
        new FiltrosDonacionDTO(null, null, null, null, null, null, null, hoy.minusYears(1), hoy), 0, 9));
    var personasHumanas = intentar(personaHumanaService::findAll);
    var personasJuridicas = intentar(personaJuridicaService::findAll);
    var entidades = intentar(() -> entidadBeneficiariaService.findAll(null, 0, 9));
    Integer donantesRegistrados = personasHumanas.isPresent() && personasJuridicas.isPresent()
        ? personasHumanas.get().size() + personasJuridicas.get().size()
        : null;

    model.addAttribute("necesidades", necesidades.content());
    model.addAttribute("donacionesUltimoAnio", 0);
    model.addAttribute("donantesRegistrados", donantesRegistrados);
    model.addAttribute("entidadesAliadas", entidades.map(ent -> ent.content().size()).orElse(null));
    model.addAttribute("datosIncompletos", necesidades.content().isEmpty() || donacionesUltimoAnio.content().isEmpty()
        || personasHumanas.isEmpty() || personasJuridicas.isEmpty() || entidades.isEmpty());
    */

    model.addAttribute("necesidades", 1);
    model.addAttribute("donacionesUltimoAnio", 1);
    model.addAttribute("donantesRegistrados", 1);
    model.addAttribute("entidadesAliadas", 1);
    model.addAttribute("datosIncompletos", 1);
    return "landing";
  }

  @GetMapping("/favicon.ico")
  public String favicon() {
    return "redirect:/images/logo.svg";
  }

  @GetMapping("/mantenimiento")
  public String mostrarPantallaMantenimiento() {
    return "mantenimiento/index";
  }
}
