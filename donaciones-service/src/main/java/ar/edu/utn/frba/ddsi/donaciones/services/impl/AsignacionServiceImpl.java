package ar.edu.utn.frba.ddsi.donaciones.services.impl;


import ar.edu.utn.frba.ddsi.common.events.NotificacionEvent;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.ResourceNotFoundException;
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
import ar.edu.utn.frba.ddsi.donaciones.services.AsignacionService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AsignacionServiceImpl implements AsignacionService {
  private final DonacionRepository donacionRepository;
  private final NecesidadRepository necesidadRepository;
  private final List<Algoritmo> algoritmosAsignacion;
  // aca se guardan los rankings generados del dia
  private final AsignacionRepository asignacionRepository;
  private final RabbitTemplate rabbitTemplate;

  public AsignacionServiceImpl(DonacionRepository donacionRepository, NecesidadRepository necesidadRepository, List<Algoritmo> algoritmosAsignacion, AsignacionRepository asignacionRepository, RabbitTemplate rabbitTemplate) {
    this.donacionRepository = donacionRepository;
    this.necesidadRepository = necesidadRepository;
    this.algoritmosAsignacion = algoritmosAsignacion;
    this.asignacionRepository = asignacionRepository;
    this.rabbitTemplate = rabbitTemplate;
  }
  //se puede hacer una clase aparte scheduler para poder llevar a cabo esto
  //ademas de persistir la lista de rankings en alguna base de datos en lugar de guardala en memoria
  //y crear un endpoint para acceder a los rankings de asignacion del dia

  @Override
  public void cargarRankings() {
    List<CandidatosAsignacionDonacion> rankingsDelDia = this.generarRankings();
    this.asignacionRepository.saveAll(rankingsDelDia);
  }

  @Override
  public List<CandidatosAsignacionDonacion> generarRankings() {
    FiltrosDonacion filtroPorEstadoDeposito = new FiltrosDonacion();
    filtroPorEstadoDeposito.setEstadoDonacion(EstadoDonacion.EN_DEPOSITO);
    List<DonacionSegmentada> donacionesEnDeposito = donacionRepository.getAllFiltered(filtroPorEstadoDeposito);

    List<Necesidad> necesidadesPendientes = necesidadRepository.buscarNecesidadesActivas();

    //CONSEGUIMOS TODAS LAS NECESIDADES ASOCIADAS A NECESIDADES PENDIENTES Y LUEGO CONSEGUIMOS LAS DONACIONES QUE RECIBIERON EN EL ULTIMO TRIMESTRE
    //Esto lo tenemos que hacer aparte porque agrupamos necesidades por subcategoria, y tenemos que tener una referencia a las entregas trimestrales
    //optimizacion uso un diccionario para facilitar el matcheo de necesidad con su entidad
    MetricasAsignacion metricasAsignacion = this.pedirMetricas(necesidadesPendientes);
    //rellena esta clase con todos los datos para cada algortimo(en el caso de prioridad por subatendido, necesita donaciones asociadas a entidadBen)
    //en el caso de compatibilidad semantica, necesita donaciones asociadas a entidad para una de las variables

    //AGRUPAMOS LAS NECESIDADES POR SUBCATEGORIA
    Map<Subcategoria, List<Necesidad>> necesidadesPorSubcat = necesidadesPendientes.stream()
        .collect(Collectors.groupingBy(Necesidad::getSubCategoria));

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
      return Collections.singletonList(new Ranking("Combinacion", posicionesConsolidadas));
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
    return this.donacionRepository.contarDonacionesSegun(entidad.getId(), null, EstadoDonacion.ENTREGADA, trimestre);
  }

  private Integer contarDonacionesAsociadasANecesidad(Necesidad necesidad) {
    //return this.donacionRepository.contarDonacionesSegun(null, necesidad.getId(), null, null);
    // agrego logica para que si la necesidad es recurrente se cuente desde el dia que corresponde
    LocalDate desde = null;

    if (necesidad.esRecurrente()) {
      desde = obtenerInicioPeriodoVigente(necesidad);
    }

    return this.donacionRepository.contarDonacionesSegun(
        null,
        necesidad.getId(),
        null,
        desde
    );

  }

  private MetricasAsignacion pedirMetricas(List<Necesidad> necesidadesPendientes) {
    Map<Long, Integer> entregasTrimestrales = necesidadesPendientes.stream()
        .map(Necesidad::getEntidadBeneficiaria)
        .distinct() //saca repetidos
        .collect(Collectors.toMap(
            EntidadBeneficiaria::getId,
            this::contarDonacionesUltimoTrimestre
        ));
    Map<Long, Integer> progresoNecesidades = necesidadesPendientes.stream()
        .collect(Collectors.toMap(
            Necesidad::getId,
            this::contarDonacionesAsociadasANecesidad
        ));
    return new MetricasAsignacion(entregasTrimestrales, progresoNecesidades);
  }

  @Override
  public List<CandidatosAsignacionDonacion> obtenerRankingsDelDia() {
    return this.asignacionRepository.findAll();
  }

  @Override
  public void confirmarAsignacionFinal(Long idDonacion, Long idNecesidadElegida) {
    DonacionSegmentada donacion = donacionRepository.findById(idDonacion)
        .orElseThrow(() -> new ResourceNotFoundException("No existe la donación con iD:" + idDonacion));

    Necesidad necesidad = necesidadRepository.findById(idNecesidadElegida)
        .orElseThrow(() -> new ResourceNotFoundException("No existe la necesidad con iD:" + idNecesidadElegida));

    donacion.asignarA(necesidad);
    donacionRepository.save(donacion);

    Integer cantidadAsignadaAEntidad = contarDonacionesAsociadasANecesidad(necesidad); // reutilizo el metodo ya creado en vez de acceder al repositorio directamente

    //Integer cantidadAsignadaAEntidad = donacionRepository.contarDonacionesSegun(null, idNecesidadElegida, null, null);
    if (necesidad.estaSatisfecha(cantidadAsignadaAEntidad)) {
      necesidad.completada(); //TODO: Pensar como hacer para que si la necesidad se marca como completa vuelva a estar activa si es recurrente
    }

    EntidadBeneficiaria entidad = necesidad.getEntidadBeneficiaria();
    //TODO: Verificar si es la mejor forma de notificar a la entidad Beneficiaria, ya que, son datos hardcodeados
    NotificacionEvent eventoBeneficiario = new NotificacionEvent(
        entidad.getRazonSocial(),
        entidad.obtenerRepresentantes().getFirst().getMedioContacto().getTipo().name(),
        entidad.obtenerRepresentantes().getFirst().getMedioContacto().getValor(),
        "Se les ha asignado una nueva donación para cubrir la necesidad: " + necesidad.getDescripcion()
    );
    this.rabbitTemplate.convertAndSend("notificaciones.queue", eventoBeneficiario);

    //notificacion al donante por asignacion a una donacion suya
    String aliasDonante;
    String tipoMedioContacto;
    String valorMedioContacto;

    if(donacion.getLoteDonacion().getDonanteHumano() != null){
      PersonaHumana donante = donacion.getLoteDonacion().getDonanteHumano();
      aliasDonante = donante.getNombre();
      tipoMedioContacto = donante.obtenerMediosContacto().getFirst().getTipo().name();
      valorMedioContacto = donante.obtenerMediosContacto().getFirst().getValor();
    }else{
      PersonaJuridica donante = donacion.getLoteDonacion().getDonanteJuridico();
      aliasDonante = donante.getRazonSocial();
      tipoMedioContacto = donante.obtenerMediosContacto().getFirst().getTipo().name();
      valorMedioContacto = donante.obtenerMediosContacto().getFirst().getValor();
    }
    NotificacionEvent eventoDonante = new NotificacionEvent(
        aliasDonante,
        tipoMedioContacto,
        valorMedioContacto,
        "Una Donacion fue asignada a : " + entidad.getRazonSocial()
    );
    this.rabbitTemplate.convertAndSend("notificaciones.queue", eventoDonante);

    // habria que limpiar este ranking del repositorio temporal porque ya se resolvió
    // asignacionRepository.eliminarPorAlgoritmo(idNecesidad); (me imagino algo asi)
  }

  // sirve para saber en cuando fue el inicio del periodo actual de la necesidad
  // ya que si es recurrente y la necesidad no cumplio dicho periodo no se considera satisfecha

  // quiza podria ir en el service de la necesidad?
  private LocalDate obtenerInicioPeriodoVigente(Necesidad necesidad) {
    LocalDate inicio = necesidad.getFechaCreacion();
    LocalDate hoy = LocalDate.now();

    while (true) {

      LocalDate siguientePeriodo;

      switch (necesidad.getPeriodo()) {
        case DIARIO:
          siguientePeriodo = inicio.plusDays(1);
          break;

        case SEMANAL:
          siguientePeriodo = inicio.plusWeeks(1);
          break;

        case MENSUAL:
          siguientePeriodo = inicio.plusMonths(1);
          break;

        case ANUAL:
          siguientePeriodo = inicio.plusYears(1);
          break;

        default:
          throw new IllegalStateException();
      }

      if (siguientePeriodo.isAfter(hoy)) {
        return inicio;
      }

      inicio = siguientePeriodo;
    }
  }

}


