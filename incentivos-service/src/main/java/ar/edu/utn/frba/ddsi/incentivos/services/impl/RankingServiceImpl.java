package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingRequest;
import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingResponse;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.incentivos.mappers.RankingMapper;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.RankingMensual;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.incentivos.services.RankingService;
import lombok.RequiredArgsConstructor;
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
    return this.rankingRepository.findAll().stream().map(this.mapper::toResponse).toList();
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
}
