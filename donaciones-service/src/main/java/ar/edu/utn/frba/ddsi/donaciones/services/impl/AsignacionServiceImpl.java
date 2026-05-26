package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.Algoritmo;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.DatosExternos;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.PuntuacionNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.Ranking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.AsignacionService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.toList;

@Service
public class AsignacionServiceImpl implements AsignacionService {
  private final DonacionRepository donacionRepository;
  private final NecesidadRepository necesidadRepository;
  private final List<Algoritmo> algoritmosAsignacion;
  public AsignacionServiceImpl(DonacionRepository donacionRepository, NecesidadRepository necesidadRepository, List<Algoritmo> algoritmosAsignacion){
    this.donacionRepository = donacionRepository;
    this.necesidadRepository = necesidadRepository;
    this.algoritmosAsignacion = algoritmosAsignacion;
  }

  @Override
  public List<Ranking> generarRankings() {
    FiltrosDonacion filtroPorEstadoDeposito = new FiltrosDonacion();
    filtroPorEstadoDeposito.setEstadoDonacion(EstadoDonacion.EN_DEPOSITO);
    List<DonacionSegmentada> donacionesEnDeposito = donacionRepository.getAllFiltered(filtroPorEstadoDeposito);

    List<Necesidad> necesidadesPendientes = necesidadRepository.buscarNecesidadesActivas();

    //CONSEGUIMOS TODAS LAS NECESIDADES ASOCIADAS A NECESIDADES PENDIENTES Y LUEGO CONSEGUIMOS LAS DONACIONES QUE RECIBIERON EN EL ULTIMO TRIMESTRE
    //Esto lo tenemos que hacer aparte porque agrupamos necesidades por subcategoria, y tenemos que tener una referencia a las entregas trimestrales
    //optimizacion uso un diccionario para facilitar el matcheo de necesidad con su entidad
    DatosExternos datosExternos = this.pedirDatosExternos(necesidadesPendientes);
    //rellena esta clase con todos los datos para cada algortimo(en el caso de prioridad por subatendido, necesita donaciones asociadas a entidadBen)
    //en el caso de compatibilidad semantica, necesita donaciones asociadas a entidad para una de las variables

    //AGRUPAMOS LAS NECESIDADES POR SUBCATEGORIA
    Map<Subcategoria, List<Necesidad>> necesidadesPorSubcat = necesidadesPendientes.stream()
        .collect(Collectors.groupingBy(Necesidad::getSubCategoria));

    List<Ranking> rankingsFinales = new ArrayList<>();

    for (DonacionSegmentada donacion : donacionesEnDeposito) {

      // si no hay un grupo de necesidades que coincida de subcategoria, salteas la donacion
      List<Necesidad> necesidadesCandidatas = necesidadesPorSubcat
          .getOrDefault(donacion.getSubCategoria(), Collections.emptyList());

      if (necesidadesCandidatas.isEmpty()) continue;

      List<Ranking> rankingsPorDonacion = algoritmosAsignacion.stream()
          .map(algoritmo -> algoritmo.buscarCandidatos(donacion, necesidadesCandidatas, datosExternos))
          .filter(ranking -> !ranking.getCandidatos().isEmpty())
          .toList();

      rankingsFinales = combinarRankings(donacion, rankingsPorDonacion);
    }
    return rankingsFinales;
  }

  private List<Ranking> combinarRankings (DonacionSegmentada donacion, List<Ranking> rankings) {
    if(rankings.size() <= 1)
      return rankings;

    // 1. Extraemos las necesidades del primer ranking como base de comparación
    Set<Necesidad> interseccionNecesidades = rankings.getFirst().getCandidatos().stream()
        .map(PuntuacionNecesidad::necesidad)
        .collect(Collectors.toCollection(HashSet::new));

    // 2. Reducimos el conjunto reteniendo solo las que aparecen en TODOS los demás rankings
    for (int i = 1; i < rankings.size(); i++) {
      Set<Necesidad> necesidadesAlgoritmoActual = rankings.get(i).getCandidatos().stream()
          .map(PuntuacionNecesidad::necesidad)
          .collect(Collectors.toSet());

      // Operación matemática de intersección: borra lo que no coincide
      interseccionNecesidades.retainAll(necesidadesAlgoritmoActual);
    }

    // 3. Si sobrevivió alguna necesidad, hay acuerdo unánime entre los N algoritmos
    if (!interseccionNecesidades.isEmpty()) {
      // Consolidamos promediando los puntajes de las necesidades ganadoras?
      List<PuntuacionNecesidad> posicionesConsolidadas = calcularPromediosConsensuados(rankings, interseccionNecesidades);

      return Collections.singletonList(new Ranking("Combinacion", posicionesConsolidadas));
    }

    // 4. Si una sola necesidad no coincidió en los N algoritmos, se devuelven todos por separado
    return rankings;
  }

  private List<PuntuacionNecesidad> calcularPromediosConsensuados(List<Ranking> rankings, Set<Necesidad> necesidadesGanadoras) {
    Map<Necesidad, Double> acumuladorPuntajes = new HashMap<>();
    int totalAlgoritmos = rankings.size();

    for (Ranking r : rankings) {
      for (PuntuacionNecesidad p : r.getCandidatos()) {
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

  private Integer contarDonacionesUltimoTrimestre(EntidadBeneficiaria entidad) {
    LocalDate trimestre = LocalDate.now().minusMonths(3);
    return this.donacionRepository.contarDonacionesSegun(entidad.getId(), null,EstadoDonacion.ENTREGADA, trimestre);
  }

  private Integer contarDonacionesAsociadasANecesidad(Necesidad necesidad){
    return this.donacionRepository.contarDonacionesSegun(null, necesidad.getId(),null,null);
  }

  private DatosExternos pedirDatosExternos(List<Necesidad> necesidadesPendientes){
    Map<Long, Integer> entregasTrimestrales = necesidadesPendientes.stream()
        .map(Necesidad::getEntidadBeneficiaria)
        .distinct() //saca repetidos
        .collect(Collectors.toMap(
            EntidadBeneficiaria::getId,
            this::contarDonacionesUltimoTrimestre
        ));
    Map<Long, Integer> progresoNecesidades = necesidadesPendientes.stream()
        .collect(Collectors.toMap(
            Necesidad :: getId,
            this::contarDonacionesAsociadasANecesidad
        ));
    return new DatosExternos(entregasTrimestrales, progresoNecesidades);
  }
}
