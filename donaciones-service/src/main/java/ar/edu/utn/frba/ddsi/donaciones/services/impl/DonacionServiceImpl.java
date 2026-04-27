package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.ItemBienDTO;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.CargaUnica;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Donacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.flatMapping;
import static java.util.stream.Collectors.toList;


@Service
public class DonacionServiceImpl implements DonacionService {

  private final DonacionRepository donacionRepository;
  private final SegmentacionServiceImpl segmentacionService;

  public DonacionServiceImpl(DonacionRepository donacionRepository, SegmentacionServiceImpl segmentacionService) {
    this.donacionRepository = donacionRepository;
    this.segmentacionService = segmentacionService;
  }
/*
  @Override
  public void registrarCarga(Long idDonante, List<ItemBienDTO> itemBienesDTO) {
    List<ItemBien> itemBienes = itemBienesDTO.stream()
        .map(ItemBien::fromDTO)
        .collect(toList());
    CargaUnica cargaNueva = segmentacionService.segmentarCarga(idDonante, itemBienes);
  }
*/
  @Override
  public List<DonacionResponse> registrarCarga(Long idDonante, String descripcion, List<ItemBien> itemBienes) {
    CargaUnica cargaNueva = segmentacionService.segmentarCarga(idDonante, descripcion, itemBienes);
    List<Donacion> donaciones = cargaNueva.getDonaciones();
    return donacionRepository.saveAll(donaciones).stream().map(this::toResponse).toList();
}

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
  private DonacionResponse toResponse(Donacion donacion) {
    return new DonacionResponse(
      donacion.getIdDonacion(),
      donacion.getBienes(),
      donacion.getSubCategoria(),
      donacion.getEstadoDonacion(),
      donacion.getIdDonante(),
      donacion.getFechaRegistro()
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
