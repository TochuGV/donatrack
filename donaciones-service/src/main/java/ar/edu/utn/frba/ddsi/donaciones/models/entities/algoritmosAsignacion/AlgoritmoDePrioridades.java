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
    Map<Long, Integer> entregasTrimestrales = datosExternos.getDonacionesPorEntidadBeneficiaria();

    List<PuntuacionNecesidad> puntuacionNecesidades = necesidades.stream()
        .map(necesidad -> calcularPuntaje(donacion, necesidad, entregasTrimestrales))
        .sorted(Comparator.comparingDouble(PuntuacionNecesidad::puntaje)
            .reversed())
        .limit(10)
        .toList();

    return new Ranking("Prioridad a SubAtendidos" ,puntuacionNecesidades);
  }

  private PuntuacionNecesidad calcularPuntaje (DonacionSegmentada donacion, Necesidad necesidad, Map<Long, Integer> entregasTrimestrales) {
    Long entidadId = necesidad.getEntidadBeneficiaria().getId();;
    int donacionesRecibidas = entregasTrimestrales.getOrDefault(entidadId, 0);

    double prioridad = 1.0 /(1 + (config.getFactorSuavizado() * donacionesRecibidas));

    return new PuntuacionNecesidad(necesidad, prioridad);
  }
}
