package ar.edu.utn.frba.ddsi.donaciones.services.impl;


import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.conEntidad;
import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.conEstadoActual;
import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.conIdDonante;
import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.conNecesidad;
import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.conSubcategoria;
import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.creadaDesde;
import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.DonacionEspecificaciones.creadaHasta;
import static ar.edu.utn.frba.ddsi.donaciones.utils.filtros.NecesidadEspecificaciones.estaActiva;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.CandidatosAsignacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.AsignacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.Algoritmo;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.CandidatosAsignacionDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.MetricasAsignacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.PuntuacionNecesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.Ranking;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.entidadBeneficiaria.EntidadBeneficiaria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.necesidad.Necesidad;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.AsignacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.NecesidadRepository;
import ar.edu.utn.frba.ddsi.donaciones.events.DonacionesEventPublisher;
import ar.edu.utn.frba.ddsi.donaciones.services.AsignacionService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;

import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosNecesidades;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;


import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AsignacionServiceImpl implements AsignacionService {
  private final DonacionRepository donacionRepository;
  private final NecesidadRepository necesidadRepository;
  private final List<Algoritmo> algoritmosAsignacion;
  // aca se guardan los rankings generados del dia
  private final AsignacionRepository asignacionRepository;
  private final DonacionesEventPublisher donacionesEventPublisher;
  private final AsignacionMapper mapper;

  public AsignacionServiceImpl(DonacionRepository donacionRepository, NecesidadRepository necesidadRepository, List<Algoritmo> algoritmosAsignacion, AsignacionRepository asignacionRepository, DonacionesEventPublisher donacionesEventPublisher, AsignacionMapper mapper) {
    this.donacionRepository = donacionRepository;
    this.necesidadRepository = necesidadRepository;
    this.algoritmosAsignacion = algoritmosAsignacion;
    this.asignacionRepository = asignacionRepository;
    this.donacionesEventPublisher = donacionesEventPublisher;
    this.mapper = mapper;
  }

  @Override
  public void cargarRankings() {
    List<CandidatosAsignacionDonacion> rankingsDelDia = this.generarRankings();
    asignacionRepository.deleteAll();
    asignacionRepository.saveAll(rankingsDelDia);
  }

  @Override
  public List<CandidatosAsignacionDonacion> generarRankings() {
    FiltrosDonacion filtroPorEstadoDeposito = new FiltrosDonacion();
    filtroPorEstadoDeposito.setEstadoDonacion(EstadoDonacion.EN_DEPOSITO);
    Specification<DonacionSegmentada> spec = Specification
        .where(conEstadoActual(filtroPorEstadoDeposito.getEstadoDonacion()));
    List<DonacionSegmentada> donacionesEnDeposito = donacionRepository.findAll(spec);


    // CONSEGUIMOS TODAS LAS NECESIDADES ACTIVAS
    //ESTO SE DETERMINA SI EL CAMPO FECHA DE FINALIZACION ESTA EN NULL
    //ESTO ES DISTINTO A FECHA DE VENCIMIENTO QUE FUE SEPARADO EN UN CAMPO APARTE
    List<Necesidad> necesidadesActivas = obtenerNecesidadesActivas();


    Map<Long, Integer> progresoNecesidadesActivas = necesidadesActivas.stream().collect(Collectors.toMap(
        Necesidad::getId,
        Necesidad::getProgresoObjetivo
    ));

    // entregas trimestrales una sola vez
    Map<Long, Integer> entregasTrimestrales = obtenerEntregasTrimestrales(necesidadesActivas);

    // construimos las metricas para los algoritmos
    MetricasAsignacion metricasAsignacion = new MetricasAsignacion(entregasTrimestrales, progresoNecesidadesActivas);
    //rellena esta clase con todos los datos para cada algortimo(en el caso de prioridad por subatendido, necesita donaciones asociadas a entidadBen)
    //en el caso de compatibilidad semantica, necesita donaciones asociadas a entidad para una de las variables

    // AGRUPAMOS LAS NECESIDADES POR SUBCATEGORIA
    Map<Subcategoria, List<Necesidad>> necesidadesPorSubcat = necesidadesActivas.stream()
        .collect(Collectors.groupingBy(Necesidad::getSubcategoria));

    List<CandidatosAsignacionDonacion> rankingsFinales = new ArrayList<>();

    for (DonacionSegmentada donacion : donacionesEnDeposito) {

      // si no hay un grupo de necesidades que coincida de subcategoria, salteas la donacion
      List<Necesidad> necesidadesCandidatas = necesidadesPorSubcat
          .getOrDefault(donacion.getSubCategoria(), Collections.emptyList());

      if (necesidadesCandidatas.isEmpty()) continue;

      List<Ranking> rankingsPorDonacion = algoritmosAsignacion.stream()
          .map(algoritmo -> algoritmo.buscarCandidatos(donacion, necesidadesCandidatas, metricasAsignacion))
          .filter(ranking -> !ranking.candidatos().isEmpty())
          .toList();

      List<Ranking> rankingCombinado = combinarRankings(donacion, rankingsPorDonacion);
      if (!rankingCombinado.isEmpty())
        rankingsFinales.add(new CandidatosAsignacionDonacion(donacion, rankingCombinado));
    }

    return rankingsFinales;
  }

  private List<Necesidad> obtenerNecesidadesActivas() {

    Specification<Necesidad> spec = Specification.where(estaActiva());
    return this.necesidadRepository.findAll(spec);

  }

  private List<Ranking> combinarRankings(DonacionSegmentada donacion, List<Ranking> rankings) {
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

  private Integer contarDonacionesUltimoTrimestre(EntidadBeneficiaria entidad) {
    LocalDate trimestre = LocalDate.now().minusMonths(3);
    //return this.donacionRepository.contarDonacionesSegun(entidad.getId(), null, EstadoDonacion.ENTREGADA, trimestre);
    FiltrosDonacion filtroEntidad = new FiltrosDonacion();
    filtroEntidad.setEstadoDonacion(EstadoDonacion.ENTREGADA);
    filtroEntidad.setDesde(trimestre);
    Specification<DonacionSegmentada> spec = Specification
        .where(conEstadoActual(filtroEntidad.getEstadoDonacion()))
        .and(creadaDesde(filtroEntidad.getDesde().atStartOfDay()));
    return donacionRepository.findAll(spec).size();

  }

  private Map<Long, Integer> obtenerEntregasTrimestrales(List<Necesidad> necesidadesPendientes) {
    return necesidadesPendientes.stream()
        .map(Necesidad::getEntidadBeneficiaria)
        .distinct() //elimina repetidos
        .collect(Collectors.toMap(
            EntidadBeneficiaria::getId,
            this::contarDonacionesUltimoTrimestre
        ));
  }

  @Override
  public List<CandidatosAsignacionResponse> obtenerRankingsDelDia() {
    return this.asignacionRepository.findAll().stream().map(mapper::toResponse).toList();
  }

  @Transactional
  @Override
  public void confirmarAsignacion(Long idDonacion, Long idNecesidadElegida) {
    Necesidad necesidad = this.necesidadRepository.findById(idNecesidadElegida)
        .orElseThrow(() -> new ResourceNotFoundException("No existe la necesidad con iD:" + idNecesidadElegida));

    if(necesidad.estaSatisfecha()){
      throw new BusinessException("La necesidad ya esta satisfecha");
    }
    if(necesidad.estaVencida()){
      throw new BusinessException("No se puede donar a una necesidad vencida");
    }

    DonacionSegmentada donacion = this.donacionRepository.findById(idDonacion)
        .orElseThrow(() -> new ResourceNotFoundException("No existe la donación con iD:" + idDonacion));

    donacion.asignarA(necesidad);
    this.donacionRepository.save(donacion);
    necesidad.registrarProgreso(donacion.obtenerCantidadTotal());
    this.necesidadRepository.save(necesidad);

    EntidadBeneficiaria entidad = necesidad.getEntidadBeneficiaria();
    this.donacionesEventPublisher.publicarNotificacionDonacionRecibida(entidad, necesidad);

    if (donacion.getLoteDonacion().getDonanteHumano() != null) {
      PersonaHumana donante = donacion.getLoteDonacion().getDonanteHumano();
      this.donacionesEventPublisher.publicarNotificacionDonacionAsignada(donante, necesidad);
    } else {
      PersonaJuridica donante = donacion.getLoteDonacion().getDonanteJuridico();
      this.donacionesEventPublisher.publicarNotificacionDonacionAsignada(donante, necesidad);
    }

    this.asignacionRepository.deleteByDonacion_Id(idDonacion);
  }
}


