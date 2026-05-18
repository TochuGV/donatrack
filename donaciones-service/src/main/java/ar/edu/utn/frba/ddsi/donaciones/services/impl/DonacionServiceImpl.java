package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.mappers.DonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.LoteDeDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Segmentador;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class DonacionServiceImpl implements DonacionService {

  private final DonacionRepository donacionRepository;
  private final Segmentador segmentador;
  private final DonanteService donanteService;
  private final DonacionMapper mapper;

  public DonacionServiceImpl(DonacionRepository donacionRepository, Segmentador segmentador, DonanteService donanteService, DonacionMapper mapper) {
    this.donacionRepository = donacionRepository;
    this.segmentador = segmentador;
    this.donanteService = donanteService;
    this.mapper = mapper;
  }

  @Override
  public List<DonacionResponse> registrarCarga(LoteDeDonacion loteDeDonacion) {
    List<DonacionSegmentada> donaciones = segmentador.segmentarCarga(loteDeDonacion);
    //TODO
    return donacionRepository.saveAll(donaciones).stream().map(this::toResponse).toList();
  }
/*
  private LoteDeDonacion construirLoteDeDonacion (LoteDeDonacionRequest request) {
       /*if(request.idDonanteHumano() != null){
      PersonaHumana donante = this.donanteService.getById(request.idDonanteHumano());
      const itemBienes = request.bienes().stream().map(itemBienDTO -> this.mapper.toItemBien(itemBienDTO)).toList();
      new LoteDeDonacion(donante, request.descripcion(), );


    }else{

    }
    return null;
  }
*/

  @Override
  public List<DonacionResponse> getAllDonaciones() {
    return donacionRepository.findAll().stream().map(this::toResponse).toList();
  }


  /*
  public static ItemBien fromDTO(ItemBienDTO dto) {
    Bien bien = new Bien(
        dto.getDescripcion(),
        dto.getCantidad(),
        dto.getIdSubCategoria(),
        dto.getFoto(),
        dto.getCondicion(),
        dto.getEstadoFisico()
    );
    return new ItemBien(bien, dto.getCantidad());
  }
*/
  private DonacionResponse toResponse(DonacionSegmentada donacionSegmentada) {
    return new DonacionResponse(
      donacionSegmentada.getIdDonacion(),
      donacionSegmentada.getBienes(),
      donacionSegmentada.getSubCategoria(),
      donacionSegmentada.getEstadoDonacion(),
      donacionSegmentada.getIdDonante(),
      donacionSegmentada.getFechaRegistro()
    );
  }

  /*@Override
  public List<DonacionResponse> getDonacionesPorIdDonante(long idDonante) {
    return donacionRepository.findByIdDonante(idDonante).stream().map(this::toResponse).toList();
  }*/

  @Override
  public DonacionResponse getDonacionPorId(Long idDonacion) {
    return toResponse(donacionRepository.findById(idDonacion).get());
  }

  @Override
  public DonacionResponse cambiarEstadoDonacionPorId(Long idDonacion, EstadoDonacion nuevoEstado) {
    return toResponse(donacionRepository.patchEstadoById(idDonacion, nuevoEstado).get());
  }

  @Override
  public DonacionResponse deleteById(Long idDonacion) {
    return toResponse(donacionRepository.deleteById(idDonacion).get());
  }

  @Override
  public Long getIdDonantePorIdDonacion(Long idDonacion) {
    return donacionRepository.findById(idDonacion).get().getIdDonante();
  }

  @Override
  public List<DonacionResponse> getAllFilteredDonaciones(FiltrosDonacion filtros) {
    return donacionRepository.getAllFiltered(filtros).stream().map(this::toResponse).toList();
  }
}
