package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.dto.ranking.RankingRequestDTO;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.RankingRepository;
import ar.edu.utn.frba.ddsi.incentivos.services.RankingService;
import org.springframework.stereotype.Service;

@Service
public class RankingServiceImpl implements RankingService {
  private final RankingRepository repository;

  public RankingServiceImpl(RankingRepository repository) {
    this.repository = repository;
  }

  @Override
  public void crearRankingMensual(RankingRequestDTO request) {
    this.validateRankingRequest(request);
    
  }

  private void validateRankingRequest(RankingRequestDTO request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.fecha() == null) throw new BusinessException("La fecha del ranking es obligatoria");
    if (request.posiciones() == null) throw new BusinessException("Las posiciones obligatorias."); // Puede venir [] pero no null
  }
}
