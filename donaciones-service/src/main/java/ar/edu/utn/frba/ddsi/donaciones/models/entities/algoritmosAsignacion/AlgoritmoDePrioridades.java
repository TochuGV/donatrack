package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.config.ConfiguracionAlgoritmoPrioridades;
import ar.edu.utn.frba.ddsi.donaciones.config.ConfiguracionAlgoritmoSemantico;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class AlgoritmoDePrioridades implements Algoritmo{
  private final ConfiguracionAlgoritmoPrioridades config;
  public AlgoritmoDePrioridades(ConfiguracionAlgoritmoPrioridades config) {
    this.config = config;
  }

  @Override
  public Ranking buscarCandidatos(DonacionSegmentada donacion, List<Necesidad> necesidades, DatosExternos datosExternos){
    //iteramos por cada donacion, y por cada donacion, iteramos por cada necesidad

    List<PuntuacionNecesidad> puntuacionNecesidades = new ArrayList<>();
    Map<Long, Integer> entregasTrimestrales = datosExternos.getDonacionesPorEntidadBeneficiaria();
    for(Necesidad necesidad : necesidades){
      Long entidadId = necesidad.getEntidadBeneficiaria().getId();

      int donacionesRecibidas = entregasTrimestrales.getOrDefault(entidadId, 0);
      double prioridad = 1.0 /(1 + (config.getFactorSuavizado() * donacionesRecibidas));
      // Decidimos cambiar el producto por una suma dado a que debíamos mantener un número entre 0 y 1
      // Además, si NO hay donacionesRecibidas en el último trimestre, con el producto daría infinito.
      puntuacionNecesidades.add(new PuntuacionNecesidad(necesidad, prioridad));
    }
    puntuacionNecesidades.sort(Comparator.comparingDouble(PuntuacionNecesidad::puntaje).reversed());

    return new Ranking("Prioridad a SubAtendidos" ,puntuacionNecesidades.stream().limit(10).toList());
  }
}
