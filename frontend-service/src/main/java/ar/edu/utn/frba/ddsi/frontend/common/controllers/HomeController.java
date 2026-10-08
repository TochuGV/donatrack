package ar.edu.utn.frba.ddsi.frontend.common.controllers;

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
    var necesidades = intentar(()->necesidadService.findAll(0,9));
    var donacionesUltimoAnio = intentar(() -> donacionService.findAllFiltered(
        new FiltrosDonacionDTO(null, null, null, null, null, null, null, hoy.minusYears(1), hoy), 0, 9));
    var personasHumanas = intentar(personaHumanaService::findAll);
    var personasJuridicas = intentar(personaJuridicaService::findAll);
    var entidades = intentar(() -> entidadBeneficiariaService.findAll(null, 0, 9));

    Integer donantesRegistrados = personasHumanas.isPresent() && personasJuridicas.isPresent()
        ? personasHumanas.get().size() + personasJuridicas.get().size()
        : null;

    model.addAttribute("necesidades", necesidades.get().content());
    model.addAttribute("donacionesUltimoAnio", donacionesUltimoAnio.map(donacion -> donacion.content().size()).orElse(null));
    model.addAttribute("donantesRegistrados", donantesRegistrados);
    model.addAttribute("entidadesAliadas", entidades.map(ent -> ent.content().size()).orElse(null));
    model.addAttribute("datosIncompletos", necesidades.isEmpty() || donacionesUltimoAnio.isEmpty()
        || personasHumanas.isEmpty() || personasJuridicas.isEmpty() || entidades.isEmpty());
    return "landing";
  }

  private <T> Optional<T> intentar(Supplier<T> consulta) {
    try {
      return Optional.ofNullable(consulta.get());
    } catch (WebClientException ex) {
      LOGGER.warn("No se pudieron cargar todos los datos de la landing", ex);
      return Optional.empty();
    }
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
