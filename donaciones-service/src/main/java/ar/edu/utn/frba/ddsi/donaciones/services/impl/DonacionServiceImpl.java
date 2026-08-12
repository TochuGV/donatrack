package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.clients.IncentivosRestClient;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
import ar.edu.utn.frba.ddsi.donaciones.dto.entrega.EntregaResponse;
import ar.edu.utn.frba.ddsi.donaciones.exceptions.BusinessException;
import ar.edu.utn.frba.ddsi.donaciones.mappers.DonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Categoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.TipoDeProducto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.LoteDeDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Segmentador;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.CategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.LoteRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaHumanaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.PersonaJuridicaRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.SubcategoriaRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static java.util.stream.Collectors.toList;


@Service
public class DonacionServiceImpl implements DonacionService {

  private final DonacionRepository donacionRepository;
  private final DonacionMapper mapper;
  private final IncentivosRestClient incentivosRestClient;
  //private final LoteRepository loteRepository;


  public DonacionServiceImpl(DonacionRepository donacionRepository, DonacionMapper mapper, IncentivosRestClient incentivosRestClient) {
    this.donacionRepository = donacionRepository;
    this.mapper = mapper;
    this.incentivosRestClient = incentivosRestClient;
    //this.loteRepository = loteRepository;
  }

  @Override
  public List<DonacionResponse> getAll() {
    return this.donacionRepository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public DonacionResponse getById(Long idDonacion) {
    return this.mapper.toResponse(this.buscarPorId(idDonacion));
  }

  @Override
  public DonacionResponse cambiarEstadoDonacionPorId(Long idDonacion, CambiarEstadoDonacionRequest request) {
    this.validateUpdateRequest(request);

    DonacionSegmentada donacionModificada = this.buscarPorId(idDonacion);
    EstadoDonacion nuevoEstado = EstadoDonacion.valueOf(request.nuevoEstado());
    donacionModificada.cambiarEstado(nuevoEstado, request.motivo());
    this.donacionRepository.save(donacionModificada);

    if (nuevoEstado == EstadoDonacion.ENTREGADA) {
      String url = "/donaciones/" + idDonacion.toString();
      this.incentivosRestClient.enviarDonacion(new NotificacionDonacionDTO(url));
    }
    return this.mapper.toResponse(donacionModificada);
  }

  @Override
  public void delete(Long idDonacion) {
    DonacionSegmentada donacionABorrar = this.buscarPorId(idDonacion);
    this.donacionRepository.delete(donacionABorrar);
  }

  private DonacionSegmentada buscarPorId(Long id) {
    return this.donacionRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("No se encontró a ninguna donacion con el ID: " + id));
  }

  @Override
  public Long getIdDonantePorId(Long idDonacion) {
    return this.buscarPorId(idDonacion).obtenerIdDonante();
  }

  /*
  @Override
  public List<EntregaResponse> obtenerEntregasDelDia() {
    FiltrosDonacion filtros = new FiltrosDonacion();
    filtros.setEstadoDonacion(EstadoDonacion.ASIGNACION_REALIZADA);
    return this.donacionRepository.getAllFiltered(filtros).stream().map(this.mapper::toEntregaResponse).toList();

  }
 */  //TODO: Dedicir si vamos a usar una API y que API Usar : API Google o OpenStreetMap (Nominatim API)
  @Override
  public List<DonacionResponse> getAllFiltered(FiltrosDonacion filtros) {
    //return donacionRepository.getAllFiltered(filtros).stream().map(donacionSegmentada -> this.mapper.toResponse(donacionSegmentada)).toList();
    return this.donacionRepository.getAllFiltered(filtros).stream().map(this.mapper::toResponse).toList();
  }

  private void validateUpdateRequest(CambiarEstadoDonacionRequest request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.nuevoEstado() == null)
      throw new BusinessException("El nuevo estado es obligatorio.");
    if (request.motivo() == null || request.motivo().isBlank())
      throw new BusinessException("Debe proporcionar un motivo para el cambio.");
  }
}