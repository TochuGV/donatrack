package ar.edu.utn.frba.ddsi.incentivos.services.impl;

import ar.edu.utn.frba.ddsi.incentivos.clients.DonacionesRestClient;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.clients.N8nRestClient;
import ar.edu.utn.frba.ddsi.incentivos.dto.donante.*;
import ar.edu.utn.frba.ddsi.incentivos.exceptions.ResourceNotFoundException;
import ar.edu.utn.frba.ddsi.incentivos.mappers.DonanteMapper;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.categoria.Categoria;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.Donante;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.ReferenciaExterna;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.MedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.donante.medioContacto.TipoMedioContacto;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.insignia.Imagen;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.MisionCompletada;
import ar.edu.utn.frba.ddsi.incentivos.models.entities.mision.Mision;
import ar.edu.utn.frba.ddsi.incentivos.models.repositories.DonanteRepository;
import ar.edu.utn.frba.ddsi.incentivos.presets.SistemaIncentivos;
import ar.edu.utn.frba.ddsi.incentivos.publishers.IncentivoEventPublisher;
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
  private final DonacionesRestClient client;
  private final IncentivoEventPublisher incentivoEventPublisher;

  public DonanteServiceImpl(DonanteRepository repository, DonanteMapper mapper, SistemaIncentivos sistemaIncentivos, DonacionesRestClient client, IncentivoEventPublisher incentivoEventPublisher, N8nRestClient n8nClient) {
    this.repository = repository;
    this.mapper = mapper;
    this.sistemaIncentivos = sistemaIncentivos;
    this.client = client;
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
  public void procesarDonacion(ReferenciaExterna referenciaExterna, Donacion donacion){
    Donante donante = this.buscarPorReferenciaExterna(referenciaExterna);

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
    System.out.println("REFERENCIA RECIBIDA ID : " + referenciaDTO.id().toString() + " TIPO : " + referenciaDTO.tipoDonante());
    DonanteMedioContactoDTO donanteNombreContacto = this.client.buscarMedioDeContacto(referenciaDTO);
    System.out.println("NOMBRE : " + donanteNombreContacto.alias());
    System.out.println("TIPO CONTACTO : " + donanteNombreContacto.tipo());
    System.out.println("VALOR CONTACTO : " + donanteNombreContacto.valor());
    ReferenciaExterna referencia = this.mapper.toEntity(referenciaDTO);
    this.crearNuevoDonante(referencia, donanteNombreContacto);
  }

  @Override
  public void actualizarImagenMision(Long id, Integer nroMision, ImagenDTO request) {
    Donante donante = this.buscarPorId(id);

    MisionCompletada mision = donante.obtenerMisionesCompletadas().stream()
        .filter(m -> m.getNroMisionCompletada().equals(nroMision))
        .findFirst()
        .orElseThrow(() -> new RuntimeException("Misión no encontrada"));

    Imagen imagen = mision.getInsigniaObtenida().getImagen();
    imagen.setUrl(request.url());
    imagen.setDescripcion(request.descripcion());
    
    this.repository.save(donante);
  }

  private Donante crearNuevoDonante(ReferenciaExterna referencia, DonanteMedioContactoDTO donanteNombreContacto) {
    Categoria colaborador = this.sistemaIncentivos.getCategoriaInicial();
    MedioContacto contactoDonante = new MedioContacto(donanteNombreContacto.valor(), TipoMedioContacto.valueOf(donanteNombreContacto.tipo()));
    Donante donanteNuevo = new Donante(referencia, donanteNombreContacto.alias(), contactoDonante ,colaborador);
    this.repository.save(donanteNuevo);
    return donanteNuevo;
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

  private Donante buscarPorReferenciaExterna(ReferenciaExterna referenciaExterna) {
    Optional<Donante> donanteExistente = this.repository.findByReferenciaExterna(referenciaExterna);
    if (donanteExistente.isPresent())
      return donanteExistente.get();
    else
      throw new ResourceNotFoundException("No se encontró a ningún donante");
  }
}