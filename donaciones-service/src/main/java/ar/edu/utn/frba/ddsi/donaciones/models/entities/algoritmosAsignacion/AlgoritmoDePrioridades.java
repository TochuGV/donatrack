package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static java.util.stream.Collectors.toList;

public class AlgoritmoDePrioridades implements Algoritmo{
  private double factorSuavizado;
  @Override
  public Ranking buscarCandidatos(DonacionSegmentada donacion, List<Necesidad> necesidades, Map<EntidadBeneficiaria, Integer> entregasTrimestrales){
    //iteramos por cada donacion, y por cada donacion, iteramos por cada necesidad

    List<PuntuacionEntidad> puntuacionEntidades = new ArrayList<>();

    for(Necesidad necesidad : necesidades){
      EntidadBeneficiaria entidad = necesidad.getEntidadBeneficiaria();

      int donacionesRecibidas = entregasTrimestrales.getOrDefault(entidad, 0);
      double prioridad = 1L/(factorSuavizado * donacionesRecibidas);
      puntuacionEntidades.add(new PuntuacionEntidad(entidad, prioridad));
    }
    puntuacionEntidades.sort(Comparator.comparingDouble(PuntuacionEntidad::getPuntaje).reversed());

    return new Ranking(donacion, puntuacionEntidades.stream().limit(10).toList());
  }
}
