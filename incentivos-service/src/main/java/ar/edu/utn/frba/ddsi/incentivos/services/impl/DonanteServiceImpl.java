package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.clients.N8nRestClient;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.incentivos.mappers.DonanteMapper;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Imagen;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.InsigniaObtenida;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.MisionCompletada;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.presets.SistemaIncentivos;
import ar.edu.utn.frba.ddsi.incentivos.events.IncentivosEventPublisher;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class DonanteServiceImpl implements DonanteService {
  private final DonanteRepository repository;
  private final DonanteMapper mapper;
  private final SistemaIncentivos sistemaIncentivos;
  private final N8nRestClient n8nClient;
  private final IncentivosEventPublisher incentivoEventPublisher;

  public DonanteServiceImpl(DonanteRepository repository, DonanteMapper mapper, SistemaIncentivos sistemaIncentivos, IncentivosEventPublisher incentivoEventPublisher, N8nRestClient n8nClient) {
    this.repository = repository;
    this.mapper = mapper;
    this.sistemaIncentivos = sistemaIncentivos;
    this.incentivoEventPublisher = incentivoEventPublisher;
    this.n8nClient = n8nClient;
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
  public void procesarDonacion(Long id, TipoDonante tipoDonante, Donacion donacion){
    Donante donante = this.buscarPorTipoDonanteYId(id, tipoDonante);

    int cantidadMisionesAnteriores = donante.obtenerMisionesCompletadas().size();
    Categoria categoriaAnterior = donante.getCategoriaActual();

    donante.registrarDonacion(donacion);
    if(donante.getProgresoActual().completado()) this.avanzarYPublicar(donante);
    this.repository.save(donante);

    List<MisionCompletada> misionesSiguientes = donante.obtenerMisionesCompletadas();
    int cantidadMisionesSiguientes = misionesSiguientes.size();
    Categoria categoriaSiguiente = donante.getCategoriaActual();

    if (cantidadMisionesSiguientes > cantidadMisionesAnteriores) {
      MisionCompletada ultimaMision = misionesSiguientes.get(cantidadMisionesSiguientes - 1);
      this.incentivoEventPublisher.publicarNotificacionMisionCumplida(donante, ultimaMision.getMision());
    }

    if (categoriaAnterior != null && !categoriaAnterior.equals(categoriaSiguiente)) {
      this.incentivoEventPublisher.publicarNotificacionCambioCategoria(donante, categoriaSiguiente);
    }
  }

  @Override
  public void recibirNuevoDonante(ReferenciaExternaDTO referenciaDTO){
    Donante donanteNuevo = this.mapper.toEntity(referenciaDTO, this.sistemaIncentivos.getCategoriaInicial());
    this.repository.save(donanteNuevo);
  }

  @Override
  public void actualizarImagenMision(Long id, Integer nroMision, ImagenDTO request) {
    Donante donante = this.buscarPorId(id);

    MisionCompletada mision = donante.obtenerMisionesCompletadas().stream()
        .filter(m -> m.getNroMisionCompletada().equals(nroMision))
        .findFirst()
        .orElseThrow(() -> new RuntimeException("Misión no encontrada"));

    InsigniaObtenida insigniaObtenida = mision.getInsigniaObtenida();
    insigniaObtenida.setImagen(new Imagen(request.descripcion(), request.url()));
    
    this.repository.save(donante);
  }

  private void avanzarYPublicar(Donante donante){
    MisionCompletada misionCompletada = donante.avanzar();
    if (misionCompletada != null) {
      this.n8nClient.publicarAsync(new DonantePublicacionDTO(
          donante.getId(),
          donante.getNombre(),
          misionCompletada.getMision().getInsignia().getNombre(),
          misionCompletada.getMision().getInsignia().getDescripcion(),
          misionCompletada.getNroMisionCompletada()
      ));
    }
  }

  private Donante buscarPorId(Long id) {
    return this.repository.findById(id)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ningún donante con el ID: " + id));
  }

  private Donante buscarPorTipoDonanteYId(Long id, TipoDonante tipoDonante) {
    Optional<Donante> donanteExistente = this.repository.findByTipoDonanteYId(id, tipoDonante);
    if (donanteExistente.isPresent())
      return donanteExistente.get();
    else
      throw new ResourceNotFoundException("No se encontró a ningún donante");
  }
}