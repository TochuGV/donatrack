package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingDTO;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.incentivos.mappers.RankingMapper;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.ranking.RankingMensual;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.incentivos.services.RankingService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RankingServiceImpl implements RankingService {
  private final RankingRepository repository;
  private final DonanteRepository donanteRepository;
  private final RankingMapper mapper;

  public RankingServiceImpl(RankingRepository repository, DonanteRepository donanteRepository, RankingMapper mapper) {
    this.repository = repository;
    this.donanteRepository = donanteRepository;
    this.mapper = mapper;
  }

  @Override
  public void crear(RankingDTO request) {
    this.validateRankingRequest(request);

    RankingMensual rankingMensual = mapper.toEntity(request);

    request.posiciones().forEach(dto -> {
      Donante donante = donanteRepository.findByIdAndTipoDonante(dto.idDonante(), dto.tipoDonante())
              .orElseThrow(() -> new BusinessException("No existe el donante " + dto.idDonante() + " (" + dto.tipoDonante() + ")"));
      rankingMensual.agregarPosicion(mapper.toEntity(dto, donante, rankingMensual));
    });
    this.repository.save(rankingMensual);
  }

  @Override
  public List<RankingDTO> getAll() {
    return this.repository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  private void validateRankingRequest(RankingDTO request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.fecha() == null) throw new BusinessException("La fecha del ranking es obligatoria");
    if (request.posiciones() == null) throw new BusinessException("Las posiciones obligatorias."); // Puede venir [] pero no null
  }
}
