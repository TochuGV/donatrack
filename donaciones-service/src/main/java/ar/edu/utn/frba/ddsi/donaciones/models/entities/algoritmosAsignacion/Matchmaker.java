package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class Matchmaker {



  public List<Ranking> combinarRankings(DonacionSegmentada donacion, List<Ranking> rankings) {
    if (rankings.size() <= 1)
      return rankings;

    // Extraemos las necesidades SOLO del primer ranking para usarlas de campeón
    Set<Necesidad> interseccionNecesidades = rankings.getFirst().candidatos().stream()
        .map(PuntuacionNecesidad::necesidad)
        .collect(Collectors.toCollection(HashSet::new));

    // Reducimos el set reteniendo solo las que aparecen en TODOS los demás rankings
    for (int i = 1; i < rankings.size(); i++) {
      Set<Necesidad> necesidadesAlgoritmoActual = rankings.get(i).candidatos().stream()
          .map(PuntuacionNecesidad::necesidad)
          .collect(Collectors.toSet());

      // Operación de intersección, conservamos las necesidades que coinciden
      interseccionNecesidades.retainAll(necesidadesAlgoritmoActual);
    }

    // Si sobrevivió alguna necesidad, hay acuerdo entre los N algoritmos
    if (!interseccionNecesidades.isEmpty()) {
      // Consolidamos promediando los puntajes de las necesidades ganadoras?
      List<PuntuacionNecesidad> posicionesConsolidadas = calcularPromedios(rankings, interseccionNecesidades);
      return Collections.singletonList(new Ranking("Combinación", posicionesConsolidadas));
    }

    // Si ninguna necesidad coincidió en los N algoritmos, se devuelven todos por separado
    return rankings;
  }

  private List<PuntuacionNecesidad> calcularPromedios(List<Ranking> rankings, Set<Necesidad> necesidadesGanadoras) {
    Map<Necesidad, Double> acumuladorPuntajes = new HashMap<>();
    int totalAlgoritmos = rankings.size();

    for (Ranking r : rankings) {
      for (PuntuacionNecesidad p : r.candidatos()) {
        if (necesidadesGanadoras.contains(p.necesidad())) {
          acumuladorPuntajes.merge(p.necesidad(), p.puntaje(), Double::sum);
        }
      }
    }

    return acumuladorPuntajes.entrySet().stream()
        .map(e -> new PuntuacionNecesidad(e.getKey(), e.getValue() / totalAlgoritmos))
        .sorted(Comparator.comparingDouble(PuntuacionNecesidad::puntaje).reversed())
        .toList();
  }

}
