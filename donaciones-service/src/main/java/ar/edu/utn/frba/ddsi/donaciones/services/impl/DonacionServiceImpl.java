package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.*;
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

import java.util.List;

import static java.util.stream.Collectors.toList;


@Service
public class DonacionServiceImpl implements DonacionService {

  private final DonacionRepository donacionRepository;
  private final DonacionMapper mapper;
  //private final LoteRepository loteRepository;


  public DonacionServiceImpl(DonacionRepository donacionRepository, DonacionMapper mapper) {
    this.donacionRepository = donacionRepository;
    this.mapper = mapper;
    //this.loteRepository = loteRepository;
  }

  @Override
  public List<DonacionResponse> getAllDonaciones() {
    //debe haber una mejor forma de optimizar esto
    return donacionRepository.findAll().stream().map(this.mapper::toResponse).toList();
  }

  @Override
  public DonacionResponse getDonacionPorId(Long idDonacion) {
    //return (donacionRepository.findById(idDonacion).get());
    //return mapper.toResponse(donacionRepository.findById(idDonacion).get());
    return mapper.toResponse(donacionRepository.findById(idDonacion).orElseThrow(IllegalArgumentException::new));
  }

  @Override
  public DonacionResponse cambiarEstadoDonacionPorId(Long idDonacion, CambiarEstadoDonacionRequest request) {
    this.validateUpdateRequest(request);

    this.donacionRepository.findById(idDonacion).orElseThrow(IllegalArgumentException::new);
    EstadoDonacion nuevoEstado = EstadoDonacion.valueOf(request.nuevoEstado());
    DonacionSegmentada donacionModificada = this.donacionRepository.patchEstadoById(idDonacion, nuevoEstado, request.motivo())
        .orElseThrow(IllegalArgumentException::new);
    return mapper.toResponse(donacionModificada);
  }

  @Override
  public DonacionResponse delete(Long idDonacion) {
    return mapper.toResponse(donacionRepository.delete(idDonacion).orElseThrow(IllegalArgumentException::new));
  }

  @Override
  public Long getIdDonantePorIdDonacion(Long idDonacion) {
    return donacionRepository.findById(idDonacion).get().obtenerIdDonante();
  }

  @Override
  public List<DonacionResponse> getAllFilteredDonaciones(FiltrosDonacion filtros) {
    //return donacionRepository.getAllFiltered(filtros).stream().map(donacionSegmentada -> this.mapper.toResponse(donacionSegmentada)).toList();
    return donacionRepository.getAllFiltered(filtros).stream().map(this.mapper::toResponse).toList();
  }


  private void validateUpdateRequest(CambiarEstadoDonacionRequest request) {
    if (request == null) throw new BusinessException("El cuerpo de la petición es obligatorio");
    if (request.nuevoEstado() == null) throw new BusinessException("El nuevo estado es obligatorio.");
    if (request.motivo() == null || request.motivo().isBlank()) throw new BusinessException("Debe proporcionar un motivo para el cambio.");
  }
}