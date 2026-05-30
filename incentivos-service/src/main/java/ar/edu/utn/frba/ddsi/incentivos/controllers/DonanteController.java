package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.donante.DonanteResponseDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.InsigniaResponseDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.MetricasDonanteResponseDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.MisionCompletadaResponseDTO;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/donantes")
public class DonanteController {
  private final DonanteService service;

  public DonanteController(DonanteService donanteService) {
    this.service = donanteService;
  }

  @GetMapping
  public List<DonanteResponseDTO> getDonantes() {
    return this.service.getAll();
  }

  @GetMapping("/metricas/{id}")
  public MetricasDonanteResponseDTO getMetricas(@PathVariable Long id) {
    return this.service.findMetricas(id);
  }

  @GetMapping("/misiones/{id}")
  public List<MisionCompletadaResponseDTO> getMisionesCompletadas(@PathVariable Long id) {
    return this.service.findMisionesCompletadas(id);
  }

  @GetMapping("/insignias/{id}")
  public List<InsigniaResponseDTO> getInsignias(@PathVariable Long id) {
    return this.service.findInsignias(id);
  }
}
