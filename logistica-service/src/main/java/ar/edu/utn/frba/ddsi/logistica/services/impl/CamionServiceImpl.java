package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionUpdateRequest;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.CamionMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.services.CamionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CamionServiceImpl implements CamionService {
  private final CamionRepository camionRepository;
  private final CamionMapper mapper;

  @Override
  public List<CamionResponse> getAll() {
    return this.camionRepository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public CamionResponse getById(String id) {
    return this.mapper.toResponse(this.buscarPorId(id));
  }

  @Override
  public CamionResponse registrarCamion(CamionRequest request) {
    Camion camion = this.camionRepository.save(this.mapper.toEntity(request));
    return this.mapper.toResponse(camion);
  }

  @Override
  public CamionResponse actualizarChofer(String id, CamionUpdateRequest request) {
    Camion camionAModificar = this.buscarPorId(id);
    camionAModificar.setChofer(this.mapper.toEntity(request.chofer()));
    this.camionRepository.save(camionAModificar);
    return this.mapper.toResponse(camionAModificar);
  }

  @Override
  public void delete(String id) {
    Camion camionABorrar = this.buscarPorId(id);
    this.camionRepository.delete(camionABorrar);
  }

  private Camion buscarPorId(String id) {
    return this.camionRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ningun camion con el ID: " + id));
  }
}
