package ar.edu.utn.frba.ddsi.donaciones.services.impl;

import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.DonacionResponse;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.ItemBienDTO;
import ar.edu.utn.frba.ddsi.donaciones.dto.donacion.LoteDeDonacionRequest;
import ar.edu.utn.frba.ddsi.donaciones.mappers.DonacionMapper;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Bien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.EstadoDeUso;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.Foto;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.ItemBien;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.Subcategoria;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.bien.categorizacion.UnidadDeMedida;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.DonacionSegmentada;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.LoteDeDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.EstadoDonacion;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.donacion.Segmentador;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaHumana.PersonaHumana;
import ar.edu.utn.frba.ddsi.donaciones.models.entities.personaJuridica.PersonaJuridica;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.DonacionRepository;
import ar.edu.utn.frba.ddsi.donaciones.models.repositories.LoteRepository;
import ar.edu.utn.frba.ddsi.donaciones.services.CategoriaService;
import ar.edu.utn.frba.ddsi.donaciones.services.DonacionService;
import ar.edu.utn.frba.ddsi.donaciones.services.PersonaDonanteService;
import ar.edu.utn.frba.ddsi.donaciones.services.SubcategoriaService;
import ar.edu.utn.frba.ddsi.donaciones.utils.filtros.FiltrosDonacion;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

import static java.util.stream.Collectors.toList;


@Service
public class DonacionServiceImpl implements DonacionService {

  private final DonacionRepository donacionRepository;
  private final Segmentador segmentador;
  private final PersonaDonanteService donanteService;
  private final DonacionMapper mapper;
  private final LoteRepository loteRepository;
  private final SubcategoriaService subcategoriaService;
  private final CategoriaService categoriaService;

  public DonacionServiceImpl(DonacionRepository donacionRepository, Segmentador segmentador, PersonaDonanteService donanteService, DonacionMapper mapper, LoteRepository loteRepository, SubcategoriaService subcategoriaService, CategoriaService categoriaService) {
    this.donacionRepository = donacionRepository;
    this.segmentador = segmentador;
    this.donanteService = donanteService;
    this.mapper = mapper;
    this.loteRepository = loteRepository;
    this.subcategoriaService = subcategoriaService;
    this.categoriaService = categoriaService;
  }

  @Override
  public LoteDeDonacion registrarCarga(LoteDeDonacionRequest request) {
    List<ItemBien> items = construirItems(request.bienes());
    LoteDeDonacion loteDeDonacion = construirLoteDeDonacion(request, items);

    List<DonacionSegmentada> donaciones = segmentador.segmentarCarga(loteDeDonacion);
    loteDeDonacion.setDonacionesSegmentadas(donaciones);

    loteRepository.save(loteDeDonacion);
    donacionRepository.saveAll(donaciones);
    
    return loteDeDonacion;
  }

  private LoteDeDonacion construirLoteDeDonacion (LoteDeDonacionRequest request, List<ItemBien> items) {
    if(request.idDonanteHumano() != null){
      //TODO: MAPEAR
      PersonaHumana donante = this.donanteService.obtenerPorId(request.idDonanteHumano());
      return new LoteDeDonacion(donante, request.descripcion(), items);
    }else{
      //TODO: MAPEAR
      PersonaJuridica donante = this.donanteService.obtenerPorId(request.idDonanteJuridico());
      return new LoteDeDonacion(donante, request.descripcion(), items);
    }
    return null;
  }

  private ItemBien construirItemBien (ItemBienDTO itemRequest){
    String descripcion = itemRequest.descripcion();
    Subcategoria subcategoria = this.subcategoriaService.getSubcategoriaPorId(itemRequest.idSubcategoria());
    LocalDate fechaDeVencimiento = itemRequest.fechaDeVencimiento() != null
        ? itemRequest.fechaDeVencimiento()
        : null;
    EstadoDeUso estadoDeUso = itemRequest.estadoFisico() != null ? EstadoDeUso.valueOf(itemRequest.estadoFisico()) : null;
    Foto foto = itemRequest.urlFoto() != null
        ? new Foto(itemRequest.urlFoto(), itemRequest.descripcionFoto())
        : null;
    UnidadDeMedida unidadDeMedida = UnidadDeMedida.valueOf(itemRequest.unidadDeMedida());
    Bien bien = new Bien(subcategoria, descripcion, fechaDeVencimiento, estadoDeUso, foto, unidadDeMedida);

    return new ItemBien(bien, itemRequest.cantidad());
  }

  private List<ItemBien> construirItems (List<ItemBienDTO> itemsRequest) {
    return itemsRequest.stream()
        .map(this::construirItemBien)
        .collect(toList());
  }

  @Override
  public List<DonacionResponse> getAllDonaciones() {
    return donacionRepository.findAll().stream().map(this::toResponse).toList();
  }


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


  @Override
  public DonacionSegmentada getDonacionPorId(Long idDonacion) {
    return (donacionRepository.findById(idDonacion).get());
    //return toResponse(donacionRepository.findById(idDonacion).get());
  }

  @Override
  public DonacionResponse cambiarEstadoDonacionPorId(Long idDonacion, EstadoDonacion nuevoEstado) {
    return mapper.toResponse(donacionRepository.patchEstadoById(idDonacion, nuevoEstado).get());
  }

  @Override
  public DonacionResponse deleteById(Long idDonacion) {
    return mapper.toResponse(donacionRepository.deleteById(idDonacion).get());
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
