package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingDTO;
import ar.edu.utn.frba.ddsi.incentivos.services.RankingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/rankings")
public class RankingController {
  private final RankingService service;

  @GetMapping
  public List<RankingDTO> getDonantes() {
    return this.service.getAll();
  }

  @PostMapping
  public void recibirRankingMensual(@Valid @RequestBody RankingDTO request) {
    this.service.crear(request);
  }
}
