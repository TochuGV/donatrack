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
import java.util.List;

@Service
@RequiredArgsConstructor
public class RankingServiceImpl implements RankingService {
  private final RankingRepository rankingRepository;
  private final DonanteRepository donanteRepository;
  private final RankingMapper mapper;

  @Override
  public List<RankingResponse> getAll() {
    return null;
  }

  @Override
  public List<AnioRegistradoResponse> getFechasValidas(){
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
    Page<PosicionRanking> paginaPosiciones = this.rankingRepository
        .findPosicionesByAnioYMes(anio, mes, pageable);
    return this.mapper.toResponse(ranking, paginaPosiciones);
  }

  @Override
  public void crear(RankingRequest request) {
    RankingMensual rankingMensual = mapper.toEntity(request);

    request.posiciones().forEach(dto -> {
      Donante donante = donanteRepository.findByIdAndTipoDonante(dto.idDonante(), dto.tipoDonante())
              .orElseThrow(() -> new BusinessException("No existe el donante " + dto.idDonante() + " (" + dto.tipoDonante() + ")"));
      rankingMensual.agregarPosicion(mapper.toEntity(dto, donante, rankingMensual));
    });
    this.rankingRepository.save(rankingMensual);
  }

  @Override
  public PosicionRankingResponse getPosicionRankingDelMes(Long id, TipoDonante tipoDonante){
    LocalDate mesAnterior = LocalDate.now().minusMonths(1);
    RankingMensual rankingMesAnterior = this.buscarPorMesYAnio(mesAnterior.getYear(), mesAnterior.getMonthValue());

    List<PosicionRanking> topTresDonantes = rankingMesAnterior.obtenerPosiciones().stream()
        .limit(3)
        .toList();

    PosicionRanking posicionDonante = rankingMesAnterior.obtenerPosicionPorId(id, tipoDonante);
    String mensajePersonalizado = this.generarMensaje(posicionDonante);

    return this.mapper.toResponse(topTresDonantes, posicionDonante, mensajePersonalizado);
  }

  private RankingMensual buscarPorMesYAnio(Integer anio, Integer mes) {
    return this.rankingRepository.findByAnioYMes(anio, mes)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontro un Ranking para la fecha introducida"));
  }

  private String generarMensaje(PosicionRanking posicionDonante){
    if(posicionDonante.getPosicion() <= 3){
      return "Felicitaciones! Estuviste en el top 3 de mejores donantes el mes pasado";
    }else{
      return "Estuviste en la Posicion nro " +  posicionDonante.getPosicion() + " . Segui asi hasta llegar al top 3 !";
    }
  }

}
