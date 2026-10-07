package ar.edu.utn.frba.ddsi.frontend.common.controllers;

import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking.RankingResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services.RankingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class IncentivoRankingController {
  private final RankingService rankingService;

  @GetMapping("donantes/ranking")
  String listarRanking(Model model){
    List<RankingResponse> rankings = rankingService.findAll();
    model.addAttribute("rankings", rankings);
    return "donantes/ranking";
  }
}
