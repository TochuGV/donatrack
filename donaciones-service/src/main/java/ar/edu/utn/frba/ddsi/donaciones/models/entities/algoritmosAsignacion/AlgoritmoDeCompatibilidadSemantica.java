package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.config.ConfiguracionAlgoritmoSemantico;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.similarity.LevenshteinDistance;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class AlgoritmoDeCompatibilidadSemantica implements Algoritmo{

  private final ConfiguracionAlgoritmoSemantico config;
  public AlgoritmoDeCompatibilidadSemantica(ConfiguracionAlgoritmoSemantico config) {
    this.config = config;
  }

  @Override
  public Ranking buscarCandidatos(DonacionSegmentada donacion, List<Necesidad> necesidades, MetricasAsignacion metricasAsignacion){
    Map<Long, Integer> progresoNecesidades = metricasAsignacion.getDonacionesPorNecesidad();

    List<PuntuacionNecesidad> puntuacionNecesidades = necesidades.stream()
        .map(necesidad -> calcularPuntaje(donacion, necesidad, progresoNecesidades))
        .sorted(Comparator.comparingDouble(PuntuacionNecesidad::puntaje)
        .reversed())
        .limit(10)
        .toList();

    return new Ranking("Compatibilidad Semantica", puntuacionNecesidades);
  }

  private PuntuacionNecesidad calcularPuntaje (DonacionSegmentada donacion, Necesidad necesidad, Map<Long, Integer> progresoNecesidades) {
    int donacionesRecibidas = progresoNecesidades.getOrDefault(necesidad.getId(), 0);
    int cantidadFaltante = Math.max(0, necesidad.getCantidadObjetivo() - donacionesRecibidas);
    //evitamos numeros negativos por donaciones asignadas que superen cantidad objetivo (nos dijeron que era posible esto)
    //Imaginemos que otro hilo modifica esto, race condition, por si las dudas preferible chequearlo.

    double x1 = this.distLevenshtein(donacion.getSubCategoria().getNombre(), necesidad.getDescripcion());
    double x2 = this.coberturaVolumen(donacion.obtenerCantidadTotal(), cantidadFaltante);
    double x3 = this.tipoNecesidad(necesidad);

    double puntaje = config.getPesoTextual() * Math.pow(x1, 2) + config.getPesoVolumen() * x2 + config.getPesoTipo() * x3;

    return new PuntuacionNecesidad(necesidad, puntaje);
  }

  private double distLevenshtein(String nombreBien, String descripcionNecesidad){
    if (nombreBien == null || descripcionNecesidad == null) return 0.0;
    // Eliminamos tildes y convertimos a minúsculas con apache commons lang3
    String string1 = StringUtils.stripAccents(nombreBien.trim().toLowerCase());
    String string2 = StringUtils.stripAccents(descripcionNecesidad.trim().toLowerCase());
    //Si los strings están vacíos " " -> "" -> isEmpty() == true
    if (string1.isEmpty() && string2.isEmpty()) return 1.0;

    LevenshteinDistance levenshtein = LevenshteinDistance.getDefaultInstance();
    int distancia = levenshtein.apply(string1, string2);
    int maxLongitud = Math.max(string1.length(), string2.length());

    return 1 - ((double) distancia / maxLongitud);
  }

  private double coberturaVolumen(int cantDonacion, int cantObjetivo){
    if(cantObjetivo <= 0) return 0.0;

    double ratio = (double) cantDonacion / cantObjetivo;
    return ratio <= 1 ? ratio : 1 / ratio;
  }

  private double tipoNecesidad(Necesidad necesidad){
    return necesidad.esRecurrente() ? 0.5 : 1.0;
  }

}
