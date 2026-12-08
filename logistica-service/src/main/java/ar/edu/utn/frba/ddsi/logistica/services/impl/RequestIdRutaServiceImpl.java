package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.ruta.RequestIdRutaResponse;
import ar.edu.utn.frba.ddsi.logistica.mappers.RequestIdRutaMapper;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.RequestIdRutaRepository;
import ar.edu.utn.frba.ddsi.logistica.services.RequestIdRutaService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RequestIdRutaServiceImpl implements RequestIdRutaService{
  private final RequestIdRutaRepository requestIdRutaRepository;
  private final RequestIdRutaMapper requestIdRutaMapper;
  public RequestIdRutaServiceImpl(RequestIdRutaRepository requestIdRutaRepository, RequestIdRutaMapper requestIdRutaMapper){
    this.requestIdRutaRepository = requestIdRutaRepository;
    this.requestIdRutaMapper = requestIdRutaMapper;
  }

  @Override
  public List<RequestIdRutaResponse> getAll() {
    return this.requestIdRutaRepository.findAll().stream().map(this.requestIdRutaMapper::toResponse).toList();
  }

  @Override
  public Page<RequestIdRutaResponse> getAllPendientes(Pageable pageable) {
    return this.requestIdRutaRepository.findAllPendientes(pageable).map(this.requestIdRutaMapper::toResponse);
  }
}
