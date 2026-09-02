package ar.edu.utn.frba.ddsi.logistica.services.impl;

import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionRequest;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionResponse;
import ar.edu.utn.frba.ddsi.logistica.dto.camion.CamionUpdateRequest;
import ar.edu.utn.frba.ddsi.logistica.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.logistica.mappers.CamionMapper;
import ar.edu.utn.frba.ddsi.logistica.models.entities.camion.Camion;
import ar.edu.utn.frba.ddsi.logistica.models.repositories.CamionRepository;
import ar.edu.utn.frba.ddsi.logistica.services.CamionService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CamionServiceImpl implements CamionService {
  private final CamionRepository repository;
  private final CamionMapper mapper;

  public CamionServiceImpl(CamionRepository repository, CamionMapper mapper){
    this.repository = repository;
    this.mapper = mapper;
  }

  @Override
  public List<CamionResponse> getAll() {
    return this.repository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public CamionResponse getById(String id) {
    return this.mapper.toResponse(this.buscarPorId(id));
  }

  @Override
  public CamionResponse registrarCamion(CamionRequest request) {
    Camion camion = this.repository.save(this.mapper.toEntity(request));
    return this.mapper.toResponse(camion);
  }

  @Override
  public CamionResponse actualizarChofer(String id, CamionUpdateRequest request) {
    Camion camionAModificar = this.buscarPorId(id);
    camionAModificar.setChofer(this.mapper.toEntity(request.chofer()));
    this.repository.save(camionAModificar);
    return this.mapper.toResponse(camionAModificar);
  }

  @Override
  public void delete(String id) {
    Camion camionABorrar = this.buscarPorId(id);
    this.repository.delete(camionABorrar);
  }

  private Camion buscarPorId(String id) {
    return this.repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ningun camion con el ID: " + id));
  }
}
