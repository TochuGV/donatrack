package ar.edu.utn.frba.ddsi.incentivos.controllers;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.AnioRegistradoResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.PosicionRankingResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingResponse;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.services.RankingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/rankings")
public class RankingController {
  private final RankingService service;

  @GetMapping
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_RANKING')")
  public List<RankingResponse> getRankings() {
    return this.service.getAll();
  }

  @GetMapping(params = {"anio", "mes"})
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_RANKING')")
  public RankingResponse getRankingByFecha(
      @RequestParam Integer anio,
      @RequestParam Integer mes,
      @PageableDefault(size = 9) Pageable pageable) {
    return this.service.getByFecha(anio, mes, pageable);
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_RANKING')")
  public PosicionRankingResponse getPosicionRankingDelMes(@PathVariable Long id, @RequestParam TipoDonante tipoDonante){
    return this.service.getPosicionRankingDelMes(id,tipoDonante);
  }

  @PostMapping
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('GENERAR_RANKING')")
  public void recibirRankingMensual(@Valid @RequestBody RankingRequest request) {
    this.service.crear(request);
  }

  @GetMapping("/registros")
  @PreAuthorize("hasRole('ADMIN') or hasAuthority('VER_RANKING')")
  public List<AnioRegistradoResponse> getAniosValidos()
  {
    return this.service.getFechasValidas();
  }
}
