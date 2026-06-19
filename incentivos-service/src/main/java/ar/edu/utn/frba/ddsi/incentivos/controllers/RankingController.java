package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingDTO;
import ar.edu.utn.frba.ddsi.incentivos.services.RankingService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/rankings")
public class RankingController {
  private final RankingService service;

  public RankingController(RankingService service) {
    this.service = service;
  }

  @GetMapping
  public List<RankingDTO> getDonantes() {
    return this.service.getAll();
  }

  @PostMapping
  public void recibirRankingMensual(@Valid @RequestBody RankingDTO request) {
    this.service.crear(request);
  }
}
