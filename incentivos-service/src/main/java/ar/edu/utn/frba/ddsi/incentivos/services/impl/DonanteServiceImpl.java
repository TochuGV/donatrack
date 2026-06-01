package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.dto.donante.DonanteResponseDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donacion.DonacionDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.InsigniaResponseDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.MetricasDonanteResponseDTO;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.MisionCompletadaResponseDTO;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.incentivos.mappers.DonanteMapper;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.ReferenciaExterna;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.presets.SistemaIncentivos;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DonanteServiceImpl implements DonanteService {
  private DonanteRepository repository;
  private DonanteMapper mapper;
  private SistemaIncentivos sistemaIncentivos;

  public DonanteServiceImpl(DonanteRepository repository, DonanteMapper mapper, SistemaIncentivos sistemaIncentivos) {
    this.repository = repository;
    this.mapper = mapper;
    this.sistemaIncentivos = sistemaIncentivos;
  }

  @Override
  public MetricasDonanteResponseDTO findMetricas(Long id) {
    return this.mapper.toMetricasResponse(this.buscarPorId(id));
  }

  @Override
  public List<MisionCompletadaResponseDTO> findMisionesCompletadas(Long id) {
    Donante donante = this.buscarPorId(id);
    return donante.obtenerMisionesCompletadas().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public List<InsigniaResponseDTO> findInsignias(Long id) {
    Donante donante = this.buscarPorId(id);
    return donante.obtenerInsignias().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public List<DonanteResponseDTO> getAll() {
    return this.repository.findAll().stream().map(this.mapper::toResponse).toList();
  }
  
  @Override
  public void procesarDonacion(ReferenciaExterna referenciaExterna, Donacion donacion){
    Donante donante = this.buscarPorReferenciaExterna(referenciaExterna);
    donante.registrarDonacion(donacion);
    this.repository.save(donante);
  }

  private Donante crearNuevoDonante(ReferenciaExterna referencia) {
    Categoria colaborador = this.sistemaIncentivos.getCategoriaInicial();
    Donante nuevoDonante = new Donante(colaborador);
    nuevoDonante.setReferencia(referencia);
    return nuevoDonante;
  }

  private Donante buscarPorId(Long id) {
    return this.repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ningún donante con el ID: " + id));
  }

  private Donante buscarPorReferenciaExterna(ReferenciaExterna referenciaExterna) {
    return this.repository.findByReferenciaExterna(referenciaExterna)
        .orElseGet(() -> this.crearNuevoDonante(referenciaExterna));
  }
}
