package ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion;

import ar.edu.utn.frba.ddsi.donaciones.config.ConfiguracionAlgoritmoSemantico;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class AlgoritmoDeCompatibilidadSemantica implements Algoritmo{

  private final ConfiguracionAlgoritmoSemantico config;
  public AlgoritmoDeCompatibilidadSemantica(ConfiguracionAlgoritmoSemantico config) {
    this.config = config;
  }

  @Override
  public Ranking buscarCandidatos(DonacionSegmentada donacion, List<Necesidad> necesidades, DatosExternos datosExternos){
    //iteramos por cada donacion, y por cada donacion, iteramos por cada necesidad

    List<PuntuacionNecesidad> puntuacionNecesidades = new ArrayList<>();
    Map<Long, Integer> progresoNecesidades = datosExternos.getDonacionesPorNecesidad();
    for(Necesidad necesidad : necesidades){
      int donacionesRecibidas = progresoNecesidades.getOrDefault(necesidad.getId(), 0);
      double x1 = this.distLevenshtein(donacion.getSubCategoria().getNombre(), necesidad.getDescripcion());
      double x2 = this.coberturaVolumen(donacion.obtenerCantidadTotal() , donacionesRecibidas);
      double x3 = this.tipoNecesidad(necesidad);
      double puntaje = config.getPesoTextual() * Math.pow(x1, 2) + config.getPesoVolumen() * x2 + config.getPesoTipo() * x3;

      puntuacionNecesidades.add(new PuntuacionNecesidad(necesidad, puntaje));
    }
    puntuacionNecesidades.sort(Comparator.comparingDouble(PuntuacionNecesidad::puntaje).reversed());

    return new Ranking("Compatibilidad Semantica", puntuacionNecesidades.stream().limit(10).toList());
  }

  private double distLevenshtein(String nombreBien, String descripcionNecesidad){
    return 0;
  }

  private double coberturaVolumen(int cantDonacion, int cantObjetivo){
    if(cantObjetivo == 0) return 0.0;
    double ratio = (double) cantDonacion / cantObjetivo;
    return ratio <= 1 ? ratio : 1/ratio;
  }

  private double tipoNecesidad(Necesidad necesidad){
    if(necesidad.esRecurrente()){return 0.5;}
    return 1;
  }

}
