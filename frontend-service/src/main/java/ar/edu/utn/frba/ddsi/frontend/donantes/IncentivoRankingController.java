package ar.edu.utn.frba.ddsi.frontend.donantes;

import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.dto.ranking.RankingResponse;
import ar.edu.utn.frba.ddsi.frontend.backend.incentivos.services.RankingService;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class IncentivoRankingController {
  private final RankingService rankingService;
/*
  @GetMapping("donantes/ranking")
  String listarRanking(Model model){
    List<RankingResponse> rankings = rankingService.findAll();
    model.addAttribute("rankings", rankings);
    return "donantes/ranking";
  }*/

  @GetMapping("donantes/ranking")
  public String mostrarRanking(
      @RequestParam(required = false) Integer anio,
      @RequestParam(required = false) Integer mes,
      Model model){

    // Si el usuario entra por el menú de navegación, los parámetros son nulos.
    // Les asignamos el mes anterior y año actual por defecto.
    if (anio == null || mes == null) {
      LocalDate hoy = LocalDate.now();
      anio = hoy.getYear();
      mes = hoy.getMonthValue() - 1;
    }

    RankingResponse ranking = rankingService.findRankingByFecha(anio, mes);
    model.addAttribute("ranking", ranking);

    return "donantes/ranking";
  }


}
