package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.AnioRegistradoResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.PosicionRankingDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.PosicionRankingResponse;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingResponse;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.incentivos.mappers.RankingMapper;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.PosicionRanking;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.RankingMensual;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.incentivos.services.RankingService;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RankingServiceImpl implements RankingService {
  private final RankingRepository rankingRepository;
  private final DonanteRepository donanteRepository;
  private final RankingMapper mapper;

  @Override
  public List<RankingResponse> getAll() {
    return List.of();
  }

  @Override
  public List<AnioRegistradoResponse> getFechasValidas() {
    List<LocalDate> fechas = rankingRepository.findAllFechas();
//Lista de Anios con meses
    //Se agrupan por anio en un map
    Map<Integer, List<Integer>> agrupado = fechas.stream()
        .collect(Collectors.groupingBy(
            LocalDate::getYear,
            LinkedHashMap::new, // Mantiene el orden de los años
            Collectors.mapping(LocalDate::getMonthValue, Collectors.toList())
        ));
    //Se mapea a Response
    return agrupado.entrySet().stream()
        .map(entry -> this.mapper.toResponse(entry.getKey(), entry.getValue().stream().distinct().toList()))
        .toList();
  }

  @Override
  public RankingResponse getByFecha(Integer anio, Integer mes, Pageable pageable) {
    RankingMensual ranking = this.buscarPorMesYAnio(anio, mes);
    LocalDate inicio = LocalDate.of(anio, mes, 1);
    LocalDate fin = inicio.plusMonths(1);
    Page<PosicionRanking> paginaPosiciones = this.rankingRepository
        .findPosicionesByRangoFecha(inicio, fin, pageable);
    return this.mapper.toResponse(ranking, paginaPosiciones);
  }

  @Override
  @Transactional
  public void crear(RankingRequest request) {
    LocalDate fecha = request.fecha();
    LocalDate inicio = LocalDate.of(fecha.getYear(), fecha.getMonthValue(), 1);
    LocalDate fin = inicio.plusMonths(1);

    int totalDonantes = request.posiciones().size();
    int totalMisiones = request.posiciones().stream()
        .mapToInt(PosicionRankingDTO::cantidadMisionesCompletadas)
        .sum();

    // Idempotencia (Upsert): Si ya existe un ranking para el período, se reutiliza y actualiza
    RankingMensual rankingMensual = this.rankingRepository.findByRangoFecha(inicio, fin)
        .orElseGet(() -> mapper.toEntity(request));

    rankingMensual.actualizarTotales(totalDonantes, totalMisiones);
    rankingMensual.limpiarPosiciones();

    request.posiciones().forEach(dto -> {
      Donante donante = donanteRepository.findByIdAndTipoDonante(dto.idDonante(), dto.tipoDonante())
          .orElseThrow(() -> new BusinessException("No existe el donante " + dto.idDonante() + " (" + dto.tipoDonante() + ")"));
      rankingMensual.agregarPosicion(mapper.toEntity(dto, donante, rankingMensual));
    });
    this.rankingRepository.save(rankingMensual);
  }

  @Override
  public PosicionRankingResponse getPosicionRankingDelMes(Long id, TipoDonante tipoDonante) {
    //Se verifica existencia de Donante
    donanteRepository.findByIdAndTipoDonante(id, tipoDonante)
        .orElseThrow(() -> new ResourceNotFoundException("No existe el donante " + id + " (" + tipoDonante + ")"));

    LocalDate mesAnterior = LocalDate.now().minusMonths(1);
    RankingMensual rankingMesAnterior = this.buscarPorMesYAnio(mesAnterior.getYear(), mesAnterior.getMonthValue());

    List<PosicionRanking> topTresDonantes = rankingMesAnterior.obtenerPosiciones().stream()
        .limit(3)
        .toList();
    //Se verifica si participo en el ranking anterior, si no participo, se hace un mensaje personalizado
    PosicionRanking posicionDonante = rankingMesAnterior.obtenerPosicionPorId(id, tipoDonante);
    String mensajePersonalizado = this.generarMensaje(posicionDonante);

    return this.mapper.toResponse(topTresDonantes, posicionDonante, mensajePersonalizado);
  }

  private RankingMensual buscarPorMesYAnio(Integer anio, Integer mes) {
    LocalDate inicio = LocalDate.of(anio, mes, 1);
    LocalDate fin = inicio.plusMonths(1);
    return this.rankingRepository.findByRangoFecha(inicio, fin)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontro un Ranking para la fecha especificada"));
  }

  private String generarMensaje(PosicionRanking posicionDonante) {
    if (posicionDonante == null) {
      return "El mes pasado no participaste. Te invitamos a realizar donaciones hasta llegar al top 3!";
    } else if (posicionDonante.getPosicion() <= 3) {
      return "Felicitaciones! Estuviste en el top 3 de mejores donantes el mes pasado";
    } else {
      return "Estuviste en la Posicion nro " + posicionDonante.getPosicion() + " . Segui asi hasta llegar al top 3 !";

    }

  }
}