package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.models.entities.algoritmosAsignacion.Algoritmo;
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
import java.util.Date;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    FiltrosDonacion filtroPorEstadoDeposito = new FiltrosDonacion(null, EstadoDonacion.EN_DEPOSITO, null, null, null, null,null);
    List<DonacionSegmentada> donacionesEnDeposito = donacionRepository.getAllFiltered(filtroPorEstadoDeposito);
    //Devuelve todas las donaciones en Deposito;
    List<Necesidad> necesidadesPendientes = necesidadRepository.buscarNecesidadesActivas();

    //CONSEGUIMOS TODAS LAS NECESIDADES ASOCIADAS A NECESIDADES PENDIENTES Y LUEGO CONSEGUIMOS LAS DONACIONES QUE RECIBIERON EN EL ULTIMO TRIMESTRE
    //Esto lo tenemos que hacer aparte porque agrupamos necesidades por subcategoria, y tenemos que tener una referencia a las entregas trimestrales
    //optimizacion uso un diccionario para facilitar el matcheo de necesidad con su entidad

    Map<EntidadBeneficiaria, Integer> entregasTrimestrales = necesidadesPendientes.stream()
        .map(Necesidad::getEntidadBeneficiaria)
        .distinct() //saca repetidos
        .collect(Collectors.toMap(
            entidad -> entidad,
            entidad -> contarDonacionesUltimoTrimestre(entidad)
        ));

    //AGRUPAMOS LAS NECESIDADES POR SUBCATEGORIA
    Map<Subcategoria, List<Necesidad>> necesidadesPorSubcat = necesidadesPendientes.stream()
        .collect(Collectors.groupingBy(Necesidad::getSubCategoria));

    List<Ranking> rankingsFinales = new ArrayList<>();

    for (DonacionSegmentada donacion : donacionesEnDeposito) {

      // si no hay un grupo de necesidades que coincida de subcategoria, salteas la donacion
      List<Necesidad> necesidadesCandidatas = necesidadesPorSubcat
          .getOrDefault(donacion.getSubCategoria(), Collections.emptyList());

      if (necesidadesCandidatas.isEmpty()) {
        continue;
      }

      // se puede hacer un foreach en vez de un for.
      //TODO: Separar listas de Rankings por Algoritmos y luego unificarlas en caso de ser necesario
      for (Algoritmo algoritmo : algoritmosAsignacion) {
        Ranking ranking = algoritmo.buscarCandidatos(donacion, necesidadesCandidatas, entregasTrimestrales);
        if (ranking != null) {
          rankingsFinales.add(ranking);
        }

      }
    }

    return rankingsFinales;
  }


  private Integer contarDonacionesUltimoTrimestre(EntidadBeneficiaria entidad) {
    //TODO: Cambiar Date por algun otro tipo de Dato, set month esta deprecado
    LocalDate trimestre = LocalDate.now().minusMonths(3);
    FiltrosDonacion filtroEntidad = new FiltrosDonacion(null, EstadoDonacion.ENTREGADA, null, null, entidad, null,trimestre);
    return donacionRepository.getAllFiltered(filtroEntidad).size();
  }
}
