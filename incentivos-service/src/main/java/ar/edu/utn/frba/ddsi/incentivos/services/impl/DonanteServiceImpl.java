package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.common.exceptions.ConflictException;
import ar.edu.utn.frba.ddsi.common.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.clients.N8nRestClient;
import ar.edu.utn.frba.ddsi.incentivos.mappers.DonanteMapper;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.TipoDonante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Imagen;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.InsigniaObtenida;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.MisionCompletada;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.RegistroPublicacion;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.presets.SistemaIncentivos;
import ar.edu.utn.frba.ddsi.incentivos.events.IncentivosEventPublisher;
import ar.edu.utn.frba.ddsi.incentivos.services.DonanteService;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DonanteServiceImpl implements DonanteService {
  private final DonanteRepository donanteRepository;
  private final DonanteMapper mapper;
  private final SistemaIncentivos sistemaIncentivos;
  private final N8nRestClient n8nClient;
  private final IncentivosEventPublisher incentivosEventPublisher;
  private final MeterRegistry meterRegistry;

  @Override
  public List<DonanteResponse> findAll() {
    return this.donanteRepository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public MetricasDonanteResponse findMetricas(Long id, TipoDonante tipoDonante) {
    return this.mapper.toMetricasResponse(this.buscarDonante(id, tipoDonante));
  }

  @Override
  public Page<MisionCompletadaResponse> findMisionesCompletadas(Long id, TipoDonante tipoDonante, Pageable pageable) {
    this.buscarDonante(id, tipoDonante); //validacion de que existe el donante
    Page<MisionCompletada> pagina = this.donanteRepository.findMisionesCompletadasById(id,tipoDonante, pageable);
    return pagina.map(this.mapper::toResponse);
  }

  @Override
  public Page<InsigniaResponse> findInsignias(Long id, TipoDonante tipoDonante, Pageable pageable) {
    this.buscarDonante(id, tipoDonante); //validacion de que existe el donante
    Page<InsigniaObtenida> pagina = this.donanteRepository.findInsigniaById(id,tipoDonante, pageable);
    return pagina.map(this.mapper::toResponse);
  }

  @Transactional
  @Override
  public void procesarDonacion(Long id, TipoDonante tipoDonante, Donacion donacion){
    Donante donante = this.buscarDonante(id, tipoDonante);

    int cantidadMisionesAnteriores = donante.obtenerMisionesCompletadas().size();
    Categoria categoriaAnterior = donante.getCategoriaActual();

    donante.registrarDonacion(donacion);
    if(donante.getProgresoActual().completado()) this.avanzarYPublicar(donante);
    this.donanteRepository.save(donante);

    List<MisionCompletada> misionesSiguientes = donante.obtenerMisionesCompletadas();
    int cantidadMisionesSiguientes = misionesSiguientes.size();
    Categoria categoriaSiguiente = donante.getCategoriaActual();

    if (cantidadMisionesSiguientes > cantidadMisionesAnteriores) {
      MisionCompletada ultimaMision = misionesSiguientes.get(cantidadMisionesSiguientes - 1);
      int completadas = cantidadMisionesSiguientes - cantidadMisionesAnteriores;
      this.incentivosEventPublisher.publicarNotificacionMisionCumplida(donante, ultimaMision.getMision());
      this.meterRegistry.counter("donatrack.incentivos.misiones.completadas", "tipo_donante", tipoDonante.name())
        .increment(completadas);
      log.info("Misión completada por donante | donanteId={} tipoDonante={} completadas={} nroMision={}",
        id, tipoDonante, completadas, ultimaMision.getNroMisionCompletada());
    }

    if (categoriaAnterior != null && !categoriaAnterior.equals(categoriaSiguiente)) {
      this.incentivosEventPublisher.publicarNotificacionCambioCategoria(donante, categoriaSiguiente);
      this.meterRegistry.counter("donatrack.incentivos.categorias.cambiadas", "tipo_donante", tipoDonante.name()).increment();
      log.info("Donante ascendió de categoría | donanteId={} tipoDonante={} categoriaAnterior={} categoriaNueva={}",
        id, tipoDonante, categoriaAnterior.getNombre(), categoriaSiguiente != null ? categoriaSiguiente.getNombre() : "N/A");
    }
  }

  @Override
  public void recibirNuevoDonante(ReferenciaExternaDTO referenciaDTO){
    TipoDonante tipoDonante = TipoDonante.valueOf(referenciaDTO.tipoDonante());
    this.donanteRepository.findByIdAndTipoDonante(referenciaDTO.id(), tipoDonante)
        .ifPresentOrElse(existente -> {
          existente.actualizarDatosContacto(
              referenciaDTO.nombre(),
              this.mapper.toEntity(referenciaDTO.medioContacto())
          );
          this.donanteRepository.save(existente);
          log.debug("Datos de contacto del donante actualizados en incentivos | donanteId={} tipoDonante={}",
              existente.getId(), existente.getTipoDonante());
        }, () -> {
          Donante donanteNuevo = this.mapper.toEntity(referenciaDTO, this.sistemaIncentivos.getCategoriaInicial());
          this.donanteRepository.save(donanteNuevo);
          log.debug("Nuevo donante registrado en incentivos | donanteId={} tipoDonante={}",
              donanteNuevo.getId(), donanteNuevo.getTipoDonante());
        });
  }

  @Transactional
  @Override
  public void actualizarImagenMision(Long id, TipoDonante tipoDonante, Integer nroMision, ImagenDTO request) {
    Donante donante = this.buscarDonante(id, tipoDonante);
    MisionCompletada mision = this.buscarMisionCompletada(donante, nroMision);

    InsigniaObtenida insigniaObtenida = mision.getInsigniaObtenida();
    insigniaObtenida.setImagen(new Imagen(request.descripcion(), request.url()));

    this.donanteRepository.save(donante);
    log.info("Imagen de insignia actualizada | donanteId={} tipoDonante={} nroMision={} url={}",
        id, tipoDonante, nroMision, request.url());
  }

  @Transactional(readOnly = true)
  @Override
  public RegistroPublicacionResponse obtenerPublicacionMision(Long id, TipoDonante tipoDonante, Integer nroMision) {
    Donante donante = this.buscarDonante(id, tipoDonante);
    MisionCompletada mision = this.buscarMisionCompletada(donante, nroMision);
    return this.mapper.toResponse(mision.getRegistroPublicacion());
  }

  @Transactional
  @Override
  public RegistroPublicacionResponse registrarPublicacionMision(
      Long id,
      TipoDonante tipoDonante,
      Integer nroMision,
      RegistroPublicacionRequest request) {
    Donante donante = this.buscarDonante(id, tipoDonante);
    MisionCompletada mision = this.buscarMisionCompletada(donante, nroMision);

    if (mision.fuePublicada()) {
      throw new ConflictException("La misión completada nro " + nroMision + " ya posee un registro de publicación");
    }

    RegistroPublicacion registro = new RegistroPublicacion(
        request.redSocial(),
        request.contenido(),
        request.descripcion(),
        request.fechaPublicacion()
    );
    mision.registrarPublicacion(registro);
    this.donanteRepository.save(donante);

    log.info("Publicación de misión registrada | donanteId={} tipoDonante={} nroMision={} redSocial={}",
        id, tipoDonante, nroMision, registro.getRedSocial());
    return this.mapper.toResponse(mision.getRegistroPublicacion());
  }

  private void avanzarYPublicar(Donante donante){
    MisionCompletada misionCompletada = donante.avanzar();
    if (misionCompletada != null) {
      DonantePublicacionDTO dto = new DonantePublicacionDTO(
          donante.getId(),
          donante.getTipoDonante(),
          donante.getNombre(),
          misionCompletada.getMision().getInsignia().getNombre(),
          misionCompletada.getMision().getInsignia().getDescripcion(),
          misionCompletada.getNroMisionCompletada()
      );
      if (TransactionSynchronizationManager.isSynchronizationActive()) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
          @Override
          public void afterCommit() {
            n8nClient.publicarAsync(dto);
          }
        });
      } else {
        this.n8nClient.publicarAsync(dto);
      }
    }
  }

  private MisionCompletada buscarMisionCompletada(Donante donante, Integer nroMision) {
    return donante.obtenerMisionesCompletadas().stream()
        .filter(m -> m.getNroMisionCompletada().equals(nroMision))
        .findFirst()
        .orElseThrow(() -> new ResourceNotFoundException("Misión completada no encontrada: " + nroMision));
  }

  private Donante buscarDonante(Long id, TipoDonante tipoDonante) {
    return this.donanteRepository.findByIdAndTipoDonante(id, tipoDonante)
        .orElseThrow(() -> new ResourceNotFoundException("No se encontró a ningún donante con el ID: " + id + "(" + tipoDonante + ")"));
  }
}