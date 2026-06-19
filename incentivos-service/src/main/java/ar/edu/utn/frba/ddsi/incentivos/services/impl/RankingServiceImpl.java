package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingDTO;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.incentivos.mappers.RankingMapper;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.incentivos.services.RankingService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RankingServiceImpl implements RankingService {
  private final RankingRepository repository;
  private final RankingMapper mapper;

  public RankingServiceImpl(RankingRepository repository, RankingMapper mapper) {
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public void crear(RankingDTO request) {
    this.validateRankingRequest(request);
    this.repository.save(mapper.toEntity(request));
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
